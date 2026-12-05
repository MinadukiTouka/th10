// Touhou 10 for Android: native entry point (libmain.so, SDL_main).
//
// This is the TH10 Android counterpart of th10-port/src/main.cpp (the Switch /
// Linux host). Everything below the host is unchanged upstream code:
//
//   files        sd=Download/th10 (or app external storage), saves in a sibling
//                "th10-save" folder                       -> src/FileHost.cpp
//   input        Android touch -> portable/input/TouchController -> analog motion
//   graphics     GLES3 on an SDL2 window                     -> portable/sdl/Renderer.cpp
//   audio        miniaudio mixer -> SDL queued audio (AAudio) -> src/AudioHost.cpp
//   fonts        FreeType, msgothic.ttc or the Android system CJK font
//                                                            -> src/FontHost.cpp
//
// What is Android-specific here:
//   * the data/save search order (mirrored by LauncherActivity.java),
//   * finger bookkeeping for the gesture policy: hold = shot, two fingers = focus,
//     release grace so a quick re-touch does not stop shooting,
//   * a bomb zone in the 4:3 pillarbox bar (right side only, like the TH08 port),
//   * the overlay Esc / quit buttons (Java) and Back -> Escape,
//   * stop stepping while the activity is in the background.
#include "../platform/Application.hpp"
#include "../src/Platform.hpp"
#include "../portable/sdl/FrameCadence.hpp"
#include "../portable/sdl/Renderer.hpp"
#include "../portable/input/TouchController.hpp"

#include <SDL.h>
#include <GLES3/gl3.h>
#include <sys/resource.h>
#include <unistd.h>
#include <cerrno>
#include <jni.h>

#include <algorithm>
#include <cctype>
#include <cmath>
#include <cstdint>
#include <cstdio>
#include <cstring>
#include <ctime>
#include <memory>
#include <set>
#include <string>
#include <vector>

using namespace th10;
using namespace th10::browser;

extern "C" {
FileSystem* files_create();void files_destroy(FileSystem*);u32 files_attach(FileSystem*,const char*);
Input* input_create();void input_destroy(Input*);GameState* game_state_create(Input*,u32);void game_state_destroy(GameState*);
GraphicsDevice* graphics_create(const GraphicsPresentation*,u32);void graphics_destroy(GraphicsDevice*);
AnimationEngine* animation_engine_create(FileSystem*,GraphicsDevice*,Rng*,Rng*,float*);void animation_engine_destroy(AnimationEngine*);
Fonts* fonts_create(GraphicsDevice*,Rng*,u32);void fonts_destroy(Fonts*);Audio* audio_create(FileSystem*);void audio_destroy(Audio*);
ScreenEffects* effects_create(AnimationEngine*,const u32*,const u32*);void effects_destroy(ScreenEffects*);
Application* application_create(FileSystem*,Input*,GameState*,AnimationEngine*,Fonts*,Audio*,ScreenEffects*);void application_destroy(Application*);
void application_touch_state(Application*,u32*);void sdl_files_root(u32);
void sdl_audio_shutdown();void sdl_fonts_shutdown();void sdl_shutdown();
void sdl_audio_pump();void sdl_audio_pause(u32);
touhou::sdl::Renderer* sdl_renderer();
}

namespace {
struct Session {
    FileSystem* files=nullptr;Input* input=nullptr;GameState* state=nullptr;GraphicsDevice* device=nullptr;
    AnimationEngine* animation=nullptr;Fonts* fonts=nullptr;Audio* audio=nullptr;ScreenEffects* effects=nullptr;Application* app=nullptr;
    Rng random{},visual{};float rate=1;u32 quitting=0;
    ~Session(){if(app)application_destroy(app);if(effects)effects_destroy(effects);if(audio)audio_destroy(audio);sdl_audio_shutdown();if(fonts)fonts_destroy(fonts);sdl_fonts_shutdown();if(animation)animation_engine_destroy(animation);if(device)graphics_destroy(device);if(state)game_state_destroy(state);if(input)input_destroy(input);if(files)files_destroy(files);sdl_shutdown();}
};
std::unique_ptr<Session> session;
std::string failure;

// Resident set size in KB: a leak shows up here long before fps collapses.
static long process_rss_kb(){
    FILE* f=std::fopen("/proc/self/statm","r");if(!f)return 0;
    long total=0,resident=0;const int n=std::fscanf(f,"%ld %ld",&total,&resident);std::fclose(f);
    return n==2?resident*(sysconf(_SC_PAGESIZE)/1024):0;
}
// Frame timing for th10-android.log. Diagnostics only: nothing here changes what
// the loop does, it just makes "60 fps" falsifiable (the game's own counter only
// reports the logic rate).
struct FrameTiming {
    double step=0,present=0,since=0;u32 frames=0;
    double max_step=0,max_delta=0,cpu_start=0,audio_sum=0,audio_max=0;
    u32 jank20=0,jank33=0,jank50=0,skips=0;
    u32 calls=0,batches=0,programs=0,resamples=0,fbo=0,copies=0,reads=0,uni=0,buf=0,draws=0,psw=0,vsw=0,tparam=0;
    void add(double s,double p,double delta){
        step+=s;present+=p;
        if(s>max_step)max_step=s;
        if(delta>max_delta)max_delta=delta;
        if(delta>.020)++jank20;
        if(delta>.033)++jank33;
        if(delta>.050)++jank50;
        if(!frames++)since=host::seconds()-s-p;
    }
    void audio(double d){audio_sum+=d;if(d>audio_max)audio_max=d;}
    // Report every 600 frames, or every 5 s when the frame rate collapses (that is
    // exactly when a window would otherwise take minutes to fill).
    bool due() const {return frames>=600||(frames&&host::seconds()-since>5.0);}
    void report(const touhou::sdl::Renderer* r,u64 io_max,u64 io_slow,u64 io_reads,u64 io_total,double cpu){
        const double elapsed=host::seconds()-since;
        const double used=std::max(0.,cpu-cpu_start);
        host::log("timing (ms/frame): step %.2f/%.2f present %.2f fps %.1f | delta max %.1f | "
                  "jank>20 %u >33 %u >50 %u skips %u | cpu %.0f%% | calls %.0f batches %.0f "
                  "prog %.1f resample %.1f fbo %.1f copy %.1f read %.1f | glcalls uni %.1f buf %.1f draw %.1f prog %.1f vao %.1f texpar %.1f | audio %.2f/%.2f "
                  "| io max %.1f slow %llu reads %llu avg %.2f | rss %ldKB | res surf %u depth %u prog %u vao %u arena %uKB",
            step*1000/frames,max_step*1000,present*1000/frames,
            elapsed>0?frames/elapsed:0.,max_delta*1000,jank20,jank33,jank50,skips,
            elapsed>0?used/elapsed*100:0.,
            r?double(r->stats.calls-calls)/frames:0.,r?double(r->stats.batches-batches)/frames:0.,
            r?double(r->stats.programCompiles-programs)/frames:0.,
            r?double(r->stats.resamples-resamples)/frames:0.,
            r?double(r->stats.framebufferBinds-fbo)/frames:0.,
            r?double(r->stats.copies-copies)/frames:0.,
            r?double(r->stats.reads-reads)/frames:0.,
            r?double(r->stats.uniformCalls-uni)/frames:0.,
            r?double(r->stats.bufferCalls-buf)/frames:0.,
            r?double(r->stats.drawCalls-draws)/frames:0.,
            r?double(r->stats.programSwitches-psw)/frames:0.,
            r?double(r->stats.vaoSwitches-vsw)/frames:0.,
            r?double(r->stats.texParamCalls-tparam)/frames:0.,
            audio_sum*1000/frames,audio_max*1000,io_max/1000.0,
            static_cast<unsigned long long>(io_slow),static_cast<unsigned long long>(io_reads),
            io_reads?double(io_total)/1000.0/double(io_reads):0.,process_rss_kb(),
            r?r->surface_count():0u,r?r->depth_count():0u,r?r->program_count():0u,r?r->layout_count():0u,r?r->arena_bytes()/1024:0u);
        calls=r?r->stats.calls:0;batches=r?r->stats.batches:0;
        programs=r?r->stats.programCompiles:0;resamples=r?r->stats.resamples:0;
        fbo=r?r->stats.framebufferBinds:0;copies=r?r->stats.copies:0;reads=r?r->stats.reads:0;
        uni=r?r->stats.uniformCalls:0;buf=r?r->stats.bufferCalls:0;draws=r?r->stats.drawCalls:0;
        psw=r?r->stats.programSwitches:0;vsw=r?r->stats.vaoSwitches:0;tparam=r?r->stats.texParamCalls:0;
        step=present=max_step=max_delta=0;frames=0;jank20=jank33=jank50=skips=0;
        audio_sum=audio_max=0;since=0;cpu_start=cpu;
    }
} timing;

Application* open_game(u32 seed){
    session=std::make_unique<Session>();auto& s=*session;sdl_files_root(0);u32 rng[]{seed,0};std::memcpy(&s.random,rng,8);std::memcpy(&s.visual,rng,8);
    s.files=files_create();if(!s.files||!files_attach(s.files,"th10.dat")){failure="Unable to open th10.dat";return nullptr;}
    const u32 parameters[]{640,480,22,1,0,0,1,0,1,1,80,0,0,0};s.input=input_create();s.state=game_state_create(s.input,0);
    s.device=graphics_create(reinterpret_cast<const GraphicsPresentation*>(parameters),0x40);if(!s.device){failure="Unable to create the OpenGL ES renderer";return nullptr;}
    s.animation=animation_engine_create(s.files,s.device,&s.random,&s.visual,&s.rate);s.fonts=fonts_create(s.device,&s.random,0);s.audio=audio_create(s.files);s.effects=effects_create(s.animation,&s.quitting,nullptr);
    s.app=application_create(s.files,s.input,s.state,s.animation,s.fonts,s.audio,s.effects);if(!s.app)failure="Unable to start the game";return s.app;
}

struct Key {const char* code;const char* sdl;u32 scan,vk;bool hosted=false;SDL_Scancode native=SDL_SCANCODE_UNKNOWN;};
#include "../portable/input/KeyboardMap.inc"
Key* key(const char* code){for(auto& k:keyboard_map)if(!std::strcmp(k.code,code))return &k;return nullptr;}
void host_key(const char* code,bool down){if(auto* k=key(code))k->hosted=down;}

touhou::input::TouchController gestures;
std::set<int> fingers;              // currently down pointer ids
std::uint32_t bomb_serial=0, escape_serial=0;
double fire_until=0;                // release grace, seconds on host::seconds()
int bomb_side=1;                    // +1 right black bar (right-handed), -1 left bar
bool cheat_move=false;              // uncapped touch movement (launcher option)

touhou::input::TouchState touch_state(){
    touhou::input::TouchState s;if(!session||!session->app)return s;u32 raw[8];application_touch_state(session->app,raw);float values[5];std::memcpy(values,raw+3,20);
    s.context=int(raw[0]);s.instance=int(raw[1]);s.ready=raw[2]!=0;s.x=values[0];s.y=values[1];s.fast=values[2];s.slow=values[3];
    // Playfield bounds of the 640x480 frame; keeps the player sprite on screen.
    s.min_x=-184;s.max_x=184;s.min_y=32;s.max_y=432;return s;
}
void cancel_touch(){gestures.cancel();fingers.clear();if(session&&session->app&&session->app->world)session->app->world->motion.target(0,0,0);}
void key(InputSnapshot& s,u32 scan,u32 vk){s.scan_keys[scan]=128;s.virtual_keys[vk]=128;if(vk>=160&&vk<=165)s.virtual_keys[16+(vk-160)/2]=128;}
}

// Called from GameActivity (the ≡ / Esc buttons and the Back key).
extern "C" JNIEXPORT void JNICALL Java_com_zun_th10_GameActivity_nativeTapEsc(JNIEnv*,jclass){
    ++escape_serial;
}

// Called from GameActivity: which black bar is the bomb zone. Mirrors the TH08
// port: right-handed -> right bar, left-handed -> left bar.
extern "C" JNIEXPORT void JNICALL Java_com_zun_th10_GameActivity_nativeSetHandedness(JNIEnv*,jclass,jint leftHanded){
    bomb_side=leftHanded?-1:1;
}

// Called from GameActivity: uncapped ("cheat") touch movement, as in the TH08
// port. The gesture layer then reports mode 2, which MotionTrack treats as an
// absolute displacement: no per-frame speed cap and no focus ratio.
extern "C" JNIEXPORT void JNICALL Java_com_zun_th10_GameActivity_nativeSetCheatMove(JNIEnv*,jclass,jboolean on){
    cheat_move=on!=JNI_FALSE;
}

namespace {
// Ask the activity to close; the game loop has already returned.
void android_finish(){
    JNIEnv* env=static_cast<JNIEnv*>(SDL_AndroidGetJNIEnv());
    jobject activity=static_cast<jobject>(SDL_AndroidGetActivity());
    if(!env||!activity)return;
    jclass cls=env->GetObjectClass(activity);
    jmethodID method=env->GetMethodID(cls,"requestFinish","()V");
    if(method)env->CallVoidMethod(activity,method);
    env->DeleteLocalRef(cls);
    env->DeleteLocalRef(activity);
}

// Surface a startup failure on the device screen (Toast) as well as in the log.
void android_show_error(const std::string& message){
    JNIEnv* env=static_cast<JNIEnv*>(SDL_AndroidGetJNIEnv());
    jobject activity=static_cast<jobject>(SDL_AndroidGetActivity());
    if(!env||!activity)return;
    jclass cls=env->GetObjectClass(activity);
    jmethodID method=env->GetMethodID(cls,"showErrorAndFinish","(Ljava/lang/String;)V");
    if(method){
        jstring text=env->NewStringUTF(message.c_str());
        env->CallVoidMethod(activity,method,text);
        if(text)env->DeleteLocalRef(text);
    }
    env->DeleteLocalRef(cls);
    env->DeleteLocalRef(activity);
}

void fatal(const std::string& message){
    host::log("fatal: %s",message.c_str());
    session.reset();
    android_show_error(message);
    SDL_Quit();
}

// One-shot environment dump. The first device log should answer "which data,
// which GPU, which audio driver, which font" without needing another build.
void log_diagnostics(){
    const auto& p=host::paths();
    struct Entry {const char* name;bool save;};
    const Entry entries[]={{"th10.dat",false},{"thbgm.dat",false},{"msgothic.ttc",false},
                           {"scoreth10.dat",true},{"th10.cfg",true}};
    for(const Entry& e:entries){
        const auto path=e.save?p.save_file(e.name):p.data_file(e.name);
        FILE* f=std::fopen(path.c_str(),"rb");
        if(!f){host::log("file: %-13s missing (%s)",e.name,e.save?"save":"data");continue;}
        std::fseek(f,0,SEEK_END);const long size=std::ftell(f);std::fclose(f);
        host::log("file: %-13s %ld bytes (%s)",e.name,size,e.save?"save":"data");
    }
    if(const auto* vendor=reinterpret_cast<const char*>(glGetString(GL_VENDOR)))
        host::log("gl vendor: %s",vendor);
    if(const auto* renderer=reinterpret_cast<const char*>(glGetString(GL_RENDERER)))
        host::log("gl renderer: %s",renderer);
    if(const auto* version=reinterpret_cast<const char*>(glGetString(GL_VERSION)))
        host::log("gl version: %s",version);
    // SDL audio is initialised lazily on the first buffer, so the driver is not
    // known yet here; AudioHost logs it when the device opens.
    int dw=0,dh=0;
    if(auto* r=sdl_renderer())SDL_GL_GetDrawableSize(r->sdl_window(),&dw,&dh);
    host::log("drawable: %dx%d",dw,dh);
}

// Touch coordinates arrive normalised; the game wants 640x480 picture space,
// which is pillarboxed inside the drawable (Renderer::picture).
void touch_event(const SDL_Event& e){
    auto* r=sdl_renderer();if(!r)return;const auto& p=r->picture;if(p.width<=0||p.height<=0)return;
    // Deliberately NOT clamped to 0..1: a drag that runs into the black bar has
    // to keep moving the target, and TouchController's playfield bounds stop the
    // player at the edge. Clamping here made horizontal movement stop dead the
    // moment the finger crossed into a bar.
    const float x=(e.tfinger.x*p.drawable_width-p.x)/p.width;
    const float y=(e.tfinger.y*p.drawable_height-p.y)/p.height;
    const bool down=e.type==SDL_FINGERDOWN, up=e.type==SDL_FINGERUP;
    const std::uint64_t now=SDL_GetTicks();
    if(down)fingers.insert(int(e.tfinger.fingerId));else if(up)fingers.erase(int(e.tfinger.fingerId));
    if(!fingers.empty())fire_until=host::seconds()+.18;   // 180 ms of shot after the last finger lifts
    // Bomb: tap the black bar on the dominant-hand side (TH08 behaviour). The
    // other bar stays drag space, and the overlay buttons are Java views on top
    // of the surface, so pressing them never reaches this path.
    if(down&&bomb_side!=0&&p.width<p.drawable_width){
        if((bomb_side>0&&x>1.f)||(bomb_side<0&&x<0.f)){++bomb_serial;return;}
    }
    const int type=down?0:up?2:1;
    const bool key_slow=session&&session->input&&session->input->snapshot.virtual_keys[16]!=0;
    gestures.pointer(type,int(e.tfinger.fingerId),x,y,now,touch_state(),key_slow);
}

// Builds the per-frame InputSnapshot: physical keyboard, then the touch gesture
// policy (which also supplies shot/focus/bomb/escape).
void native_input(Application* app){
    const auto now=host::seconds();
    const bool firing=!fingers.empty()||now<fire_until;
    gestures.controls(firing,fingers.size()>1,bomb_serial,escape_serial,0,0);
    gestures.unlimited=cheat_move;

    auto& snapshot=app->input.snapshot;std::memset(&snapshot,0,sizeof(snapshot));snapshot.focused=1;
    const u8* physical=SDL_GetKeyboardState(nullptr);
    for(const auto& k:keyboard_map)if(k.hosted||(k.native!=SDL_SCANCODE_UNKNOWN&&physical[k.native]))key(snapshot,k.scan,k.vk);
    const auto sample=gestures.sample(touch_state(),SDL_GetTicks(),
        snapshot.virtual_keys[16]!=0,snapshot.virtual_keys[37]||snapshot.virtual_keys[38]||snapshot.virtual_keys[39]||snapshot.virtual_keys[40]);
    for(const auto& k:keyboard_map)if(sample.keys[k.vk]||(k.vk>=160&&k.vk<=165&&sample.keys[16+(k.vk-160)/2]))key(snapshot,k.scan,k.vk);
    if(app->world)app->world->motion.target(sample.motion,sample.x,sample.y);
    // Touch diagnostics: one line per second while a finger is down. Kept in the
    // release build on purpose - it is the only way to see the mapped state on a
    // device without a debugger, and it costs one branch per frame.
    if(!fingers.empty()){
        static u32 touch_frames=0;
        if((++touch_frames%60)==0){
            const auto ts=touch_state();
            host::log("touch: ctx=%d ready=%d inst=%d pos=%.1f,%.1f motion=%d target=%.1f,%.1f",
                ts.context,int(ts.ready),ts.instance,ts.x,ts.y,sample.motion,sample.x,sample.y);
        }
    }
}
}

// The game's monotonic() clock: seconds of running loop (TimeHost.cpp).
extern double th10_loop_elapsed;

extern "C" void host_io_take(u64*,u64*,u64*,u64*);
extern "C" void renderer_skip_gpu(bool);
extern "C" void renderer_skip_upload(bool);
extern "C" void renderer_defer_draws(bool);
// Resident set size in KB: a leak shows up here long before fps collapses.
static long process_rss_kb(){
    FILE* f=std::fopen("/proc/self/statm","r");if(!f)return 0;
    long total=0,resident=0;const int n=std::fscanf(f,"%ld %ld",&total,&resident);std::fclose(f);
    return n==2?resident*(sysconf(_SC_PAGESIZE)/1024):0;
}
// /proc/self/stat utime+stime: separates CPU-bound frames from blocked ones.
static double process_cpu_seconds(){
    FILE* f=std::fopen("/proc/self/stat","r");if(!f)return 0;
    char buffer[1024]{};const size_t n=std::fread(buffer,1,sizeof(buffer)-1,f);std::fclose(f);buffer[n]=0;
    const char* close=std::strrchr(buffer,')');if(!close)return 0;
    long utime=0,stime=0;int field=3;
    for(char* token=std::strtok(const_cast<char*>(close+1)," ");token;token=std::strtok(nullptr," "),++field){
        if(field==14)utime=std::strtol(token,nullptr,10);
        else if(field==15){stime=std::strtol(token,nullptr,10);break;}
    }
    return double(utime+stime)/100.0;
}

int main(int,char**){
    host::locate_data(0,nullptr);
    host::log("th10-android: data %s",host::paths().data.c_str());
    host::log("th10-android: save %s",host::paths().save.c_str());
    if(!host::exists(host::paths().data_file("th10.dat"))){fatal("th10.dat not found - put it in Download/th10");return 1;}
#ifdef __ANDROID__
    // Display priority for the thread that also mixes audio.
    errno=0;const int nice_ok=setpriority(PRIO_PROCESS,0,-4);
    host::log("thread priority: %s (errno %d)",nice_ok==0?"nice -4":"unchanged",errno);
#endif
    for(auto& k:keyboard_map)k.native=SDL_GetScancodeFromName(k.sdl);

    u32 seed=u32(std::time(nullptr));
    host::log("th10-android: starting (seed %u)",seed);
    Application* app=open_game(seed);
    if(!app){fatal(failure);return 1;}
    log_diagnostics();

    constexpr double interval=touhou::sdl::FrameCadence::interval;
    double accumulator=0;
    double previous=host::seconds(),audio_remainder=0,last_flush=host::seconds();
    bool running=true,foreground=true,gpu_skipped=false,upload_skipped=false,draws_deferred=true;int result=0;
    while(running&&!result){
        SDL_Event e;while(SDL_PollEvent(&e)){
            if(e.type==SDL_QUIT)running=false;
            else if(e.type==SDL_FINGERDOWN||e.type==SDL_FINGERUP||e.type==SDL_FINGERMOTION)touch_event(e);
            else if(e.type==SDL_APP_WILLENTERBACKGROUND){foreground=false;cancel_touch();sdl_audio_pause(1);}
            else if(e.type==SDL_APP_DIDENTERFOREGROUND){foreground=true;previous=host::seconds();accumulator=0;sdl_audio_pause(0);}
            else if(e.type==SDL_WINDOWEVENT&&e.window.event==SDL_WINDOWEVENT_FOCUS_LOST){for(auto& k:keyboard_map)k.hosted=false;cancel_touch();}
        }
        if(!foreground){SDL_Delay(16);continue;}

        // Diagnostic: create <save>/skipgpu to measure the same scene without any
        // GL submission (splits game logic from rendering cost).
        {
            static u32 toggle=0;
            if((++toggle%60)==0){
                const bool want=host::exists(host::paths().save+"/skipgpu");
                if(want!=gpu_skipped){gpu_skipped=want;renderer_skip_gpu(want);host::log("skipgpu: %d",int(want));}
                const bool wantu=host::exists(host::paths().save+"/skipupload");
                if(wantu!=upload_skipped){upload_skipped=wantu;renderer_skip_upload(wantu);host::log("skipupload: %d",int(wantu));}
                const bool wantd=!host::exists(host::paths().save+"/nodefer");
                if(wantd!=draws_deferred){draws_deferred=wantd;renderer_defer_draws(wantd);host::log("deferdraw: %d",int(wantd));}
            }
        }
        const double now=host::seconds(),delta=std::clamp(now-previous,0.,.1);previous=now;
        th10_loop_elapsed+=delta;audio_remainder+=delta*1000;const auto milliseconds=u32(std::floor(audio_remainder));audio_remainder-=milliseconds;
        app->audio.advance(milliseconds);
        auto* renderer=sdl_renderer();
        if(app->world&&app->world->loading){
            const double deadline=host::seconds()+.012;
            do{app->world->advance_loading_step();}while(app->world->loading&&host::seconds()<deadline);
            app->sync_views();
            if(app->world->loading){app->engine.device.present_frame();sdl_audio_pump();accumulator=0;continue;}
        }
        // The logic is 60 Hz. Round the accumulator to the *nearest* tick instead
        // of flooring it: a 16.6 ms frame on a 60 Hz panel must not be postponed,
        // while an 11.1 ms frame on a 90 Hz panel still yields 0 ticks and is
        // re-presented below so the vsync cadence stays regular. Debt is capped at
        // two ticks so one slow frame cannot cascade into a 4x catch-up frame.
        accumulator=std::min(interval*2.0,accumulator+delta);
        u32 ticks=u32(std::floor((accumulator+interval*.25)/interval));
        ticks=std::min(ticks,2u);
        if(ticks)accumulator=std::max(0.,accumulator-ticks*interval);
        if(!ticks){
            ++timing.skips;
            app->engine.device.present_frame();
            timing.add(0,0,delta);
            const double skipped=host::seconds();if(skipped-last_flush>2.0){host::log_flush();last_flush=skipped;}
            continue;
        }
        if(renderer)renderer->defer=true;
        const touhou::sdl::Statistics before=renderer?renderer->stats:touhou::sdl::Statistics{};
        const double started=host::seconds();
        for(u32 n=0;n<ticks&&!result;++n){native_input(app);result=app->step(true);}
        const double stepped=host::seconds();
        static double last_hitch=0;
        if(stepped-started>0.080&&renderer&&stepped-last_hitch>1.0){last_hitch=stepped;
            host::log("hitch: step %.0fms ticks %u | calls +%u batches +%u programs +%u resamples +%u",
                (stepped-started)*1000,ticks,renderer->stats.calls-before.calls,
                renderer->stats.batches-before.batches,
                renderer->stats.programCompiles-before.programCompiles,
                renderer->stats.resamples-before.resamples);
        }
        if(renderer){renderer->commit();renderer->defer=false;}
        const double pump_began=host::seconds();
        sdl_audio_pump();
        const double after=host::seconds();
        timing.audio(after-pump_began);
        timing.add(stepped-started,after-stepped,delta);
        if(timing.due()){
            u64 io_max=0,io_slow=0,io_reads=0,io_total=0;host_io_take(&io_max,&io_slow,&io_reads,&io_total);
            timing.report(renderer,io_max,io_slow,io_reads,io_total,process_cpu_seconds());
        }
        if(after-last_flush>2.0){host::log_flush();last_flush=after;}
    }
    if(result==2){fatal("The game stopped with an error ("+std::to_string(app->error)+")");return 1;}
    host::log("loop exit: result=%d running=%d quitting=%u",result,int(running),session?session->quitting:0u);
    session.reset();
    android_finish();
    SDL_Quit();
    return 0;
}
