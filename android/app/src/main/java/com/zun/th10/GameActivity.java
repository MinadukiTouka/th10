package com.zun.th10;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import org.libsdl.app.SDLActivity;

import java.util.LinkedHashMap;

/**
 * The game surface: SDLActivity + the touch button overlay.
 *
 * SDL2 drives everything else (window, GLES 3 context, audio, touch and key
 * events) on its own thread, which runs libmain.so -> SDL_main(). The buttons are
 * plain Android views on top of SDL's SurfaceView, because drawing UI in the
 * ported renderer would mean adding a whole 2D path to it.
 *
 *   "≡" / round "Esc"   tap = Escape; long press (600 ms) = port menu
 *   "Bomb" / "Focus" / "Shot"  optional buttons, hidden until enabled in the
 *                       touch layout editor
 *
 * The port menu pauses the game (nativeSetPaused) and offers Resume and the
 * touch layout editor: buttons can be dragged, resized, made translucent and
 * shown/hidden, per handedness (TH08 port's editor, adapted to this overlay).
 * The layout is stored in the "port" SharedPreferences as
 * "id,x,y,size,alpha,visible;..." (x/y are screen fractions, size is dp).
 *
 * There is no quit button on purpose: leaving the game is Home, and the pause
 * menu has "return to title".
 */
public class GameActivity extends SDLActivity {
    /** Called from Java: queue an Escape key press for the game. */
    private static native void nativeTapEsc();

    /** 1 = left-handed: the bomb bar and the default layout move to the left side. */
    private static native void nativeSetHandedness(int leftHanded);

    /** Uncapped touch movement: the drag is handed to the player 1:1. */
    private static native void nativeSetCheatMove(boolean on);

    /** In-game language from the launcher: 0 ja, 1 en, 2 simplified. */
    private static native void nativeSetLanguage(int language);

    /** Pause the native game clock and audio while the port menu / editor is open. */
    private static native void nativeSetPaused(boolean paused);

    /** On-screen buttons: 0 = hold Shot, 1 = hold Focus. */
    private static native void nativeSetHeld(int action, boolean down);

    /** On-screen Bomb button: one Bomb press. */
    private static native void nativeTapBomb();

    private static final String PREFS = "port";
    private static final String KEY_LEFT_HANDED = "left_handed";
    private static final String KEY_CHEAT_MOVE = "cheat_move";
    private static final String KEY_LANGUAGE = "language";
    private static final String KEY_TOUCH_LAYOUT = "touch_layout";
    private static final String KEY_TOUCH_LAYOUT_LEFT = "touch_layout_left";
    private static final String[] LANGUAGE_IDS = {"ja", "en", "chs"};

    /** Long press on the touch Esc / ≡ buttons opens the port menu (TH08: 600 ms). */
    private static final int LONG_PRESS_MS = 600;

    // Touch controls, in the order of CTL_IDS. Each entry: x, y (fraction of the
    // screen), diameter in dp, opacity, visible (1/0). Defaults keep the old
    // two-button corner overlay and hide the optional buttons; the Bomb/Focus/
    // Shot defaults sit on the right for right-handed players and are mirrored
    // for left-handed ones.
    private static final String[] CTL_IDS = {"glyph", "esc", "bomb", "focus", "shot"};
    private static final float[][] CTL_DEFAULT = {
            {0.035f, 0.072f, 40f, 0.55f, 1f},
            {0.106f, 0.094f, 56f, 0.85f, 1f},
            {0.935f, 0.72f, 52f, 0.55f, 0f},
            {0.865f, 0.88f, 52f, 0.55f, 0f},
            {0.935f, 0.50f, 56f, 0.55f, 0f},
    };
    private static final float CTL_MIN_DP = 30f, CTL_MAX_DP = 100f;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private FrameLayout touchLayer;
    private final LinkedHashMap<String, Button> touchButtons = new LinkedHashMap<>();
    private final float[][] layout = new float[CTL_IDS.length][5];
    private boolean loadedLeftHanded;

    // Port menu (pauses the game) and touch layout editor.
    private boolean menuOpen = false;
    private AlertDialog portMenu;
    private boolean editingLayout = false;
    private String selectedCtl = null;
    private LinearLayout editorPanel;
    private TextView editorHint, editorName;
    private LinearLayout editorDetail;
    private CheckBox editorShow;
    private SeekBar editorSize, editorOpacity;
    private boolean fillingPanel = false;

    private static void tapEsc() {
        try {
            nativeTapEsc();
        } catch (Throwable ignored) {
        }
    }

    private static void pushHandedness(boolean leftHanded) {
        try {
            nativeSetHandedness(leftHanded ? 1 : 0);
        } catch (Throwable ignored) {
        }
    }

    private boolean isLeftHanded() {
        SharedPreferences p = getSharedPreferences(PREFS, MODE_PRIVATE);
        return p.getBoolean(KEY_LEFT_HANDED, false);
    }

    private static void pushCheatMove(boolean on) {
        try {
            nativeSetCheatMove(on);
        } catch (Throwable ignored) {
        }
    }

    private boolean isCheatMove() {
        SharedPreferences p = getSharedPreferences(PREFS, MODE_PRIVATE);
        return p.getBoolean(KEY_CHEAT_MOVE, false);
    }

    private int languageIndex() {
        String id = getSharedPreferences(PREFS, MODE_PRIVATE).getString(KEY_LANGUAGE, "ja");
        for (int i = 0; i < LANGUAGE_IDS.length; i++) {
            if (LANGUAGE_IDS[i].equals(id)) return i;
        }
        return 0;
    }

    private int languageIndexFromPrefs() {
        return languageIndex();
    }

    private static void pushLanguage(int language) {
        try {
            nativeSetLanguage(language);
        } catch (Throwable ignored) {
        }
    }

    private static void setPaused(boolean paused) {
        try {
            nativeSetPaused(paused);
        } catch (Throwable ignored) {
        }
    }

    private static void setHeld(int action, boolean down) {
        try {
            nativeSetHeld(action, down);
        } catch (Throwable ignored) {
        }
    }

    private static void tapBomb() {
        try {
            nativeTapBomb();
        } catch (Throwable ignored) {
        }
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        // The game thread reads this while starting, so set it before the
        // surface (and therefore SDL's main thread) comes up.
        pushLanguage(languageIndexFromPrefs());
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        addOverlay();
        requestDisplayRefreshRate();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // The launcher can change these while the game task is alive.
        pushHandedness(isLeftHanded());
        pushCheatMove(isCheatMove());
        pushLanguage(languageIndexFromPrefs());
        boolean left = isLeftHanded();
        if (touchLayer != null) {
            if (left != loadedLeftHanded && !editingLayout && !menuOpen) {
                loadedLeftHanded = left;
                loadLayout();
            }
            refreshLabels();
            applyLayout();
        }
        requestDisplayRefreshRate();
    }

    /**
     * Ask the panel to run at 60 Hz. Mountain of Faith's logic is a 60 Hz frame
     * clock; on a 90/120 Hz panel the loop can only present each game frame once
     * per display refresh, which either wastes frames or (with a naive loop) runs
     * the game fast. Asking for a fixed 60 Hz source matches the PC original and
     * the TH08 port's behaviour.
     */
    private void requestDisplayRefreshRate() {
        // 1) Pick a 60 Hz display mode explicitly. setFrameRate() is advisory on
        //    several OEM panels (Honor/OnePlus ignore seamless 90->60 changes), and
        //    a 90 Hz panel makes a 60 Hz game present in a 1-2-1 pattern.
        //    Display.getSupportedModes() and preferredDisplayModeId appeared in
        //    API 23; the try/catch below also protects older devices, but skip the
        //    block explicitly so nothing resolves the newer classes at all.
        if (Build.VERSION.SDK_INT < 23) return;
        try {
            android.view.Display display = getWindowManager().getDefaultDisplay();
            android.view.Display.Mode best = null;
            for (android.view.Display.Mode mode : display.getSupportedModes()) {
                if (Math.abs(mode.getRefreshRate() - 60f) <= 1f) {
                    if (best == null || mode.getModeId() < best.getModeId()) best = mode;
                }
            }
            if (best != null) {
                WindowManager.LayoutParams params = getWindow().getAttributes();
                if (params.preferredDisplayModeId != best.getModeId()) {
                    params.preferredDisplayModeId = best.getModeId();
                    getWindow().setAttributes(params);
                    android.util.Log.i("th10", "preferredDisplayModeId=" + best.getModeId()
                            + " refresh=" + best.getRefreshRate());
                }
            }
        } catch (Throwable ignored) {
        }

        // 2) And ask the surface for a fixed 60 Hz source. API 31+ can force the
        //    mode switch instead of only taking it when it is seamless.
        if (Build.VERSION.SDK_INT < 30) return;
        final long[] delays = {600, 2000};
        for (final long delay : delays) {
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override public void run() {
                    try {
                        Surface surface = (mSurface != null) ? mSurface.getHolder().getSurface() : null;
                        if (surface != null && surface.isValid()) {
                            if (Build.VERSION.SDK_INT >= 31) {
                                surface.setFrameRate(60f,
                                        Surface.FRAME_RATE_COMPATIBILITY_FIXED_SOURCE,
                                        Surface.CHANGE_FRAME_RATE_ALWAYS);
                            } else {
                                surface.setFrameRate(60f, Surface.FRAME_RATE_COMPATIBILITY_FIXED_SOURCE);
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }, delay);
        }
    }

    // ---------------------------------------------------------------- overlay

    private void addOverlay() {
        if (mLayout == null) return;
        loadedLeftHanded = isLeftHanded();
        loadLayout();
        touchLayer = new FrameLayout(this);
        RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.MATCH_PARENT);
        mLayout.addView(touchLayer, lp);
        for (int i = 0; i < CTL_IDS.length; i++) {
            final String id = CTL_IDS[i];
            Button b = makeTouchButton(id);
            touchButtons.put(id, b);
            touchLayer.addView(b);
            b.setOnTouchListener(touchListener(id));
        }
        touchLayer.post(new Runnable() {
            @Override public void run() { applyLayout(); }
        });
        pushHandedness(isLeftHanded());
        pushCheatMove(isCheatMove());
    }

    private String ctlLabel(String id) {
        PortText t = PortText.forContext(this);
        switch (id) {
            case "glyph": return "\u2261";
            case "esc": return "Esc";
            case "bomb": return t.lblBomb;
            case "focus": return t.lblFocus;
            case "shot": return t.lblShot;
            default: return id;
        }
    }

    private void refreshLabels() {
        for (String id : CTL_IDS) {
            Button b = touchButtons.get(id);
            if (b != null) b.setText(ctlLabel(id));
        }
    }

    private GradientDrawable roundBackground(boolean selected) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(selected ? 0x6644A6FF : 0x40000000);
        d.setStroke(Math.max(1, dp(selected ? 3 : 2)), selected ? 0xFFFFD54F : 0xCCFFFFFF);
        return d;
    }

    private Button makeTouchButton(String id) {
        Button b = new Button(this);
        b.setAllCaps(false);
        b.setText(ctlLabel(id));
        b.setTextColor(0xE6FFFFFF);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, "glyph".equals(id) ? 18f : 12f);
        b.setPadding(0, 0, 0, 0);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setGravity(Gravity.CENTER);
        b.setFocusable(false);
        b.setClickable(true);
        b.setBackground(roundBackground(false));
        return b;
    }

    private static float clamp(float v, float lo, float hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }

    private int ctlIndex(String id) {
        for (int i = 0; i < CTL_IDS.length; i++) {
            if (CTL_IDS[i].equals(id)) return i;
        }
        return -1;
    }

    private void loadLayout() {
        resetLayoutToDefaults();
        SharedPreferences p = getSharedPreferences(PREFS, MODE_PRIVATE);
        String text = p.getString(isLeftHanded() ? KEY_TOUCH_LAYOUT_LEFT : KEY_TOUCH_LAYOUT, "");
        if (text == null || text.isEmpty()) return;
        for (String item : text.split(";")) {
            String[] f = item.split(",");
            if (f.length != 6) continue;
            int i = ctlIndex(f[0]);
            if (i < 0) continue;
            try {
                layout[i][0] = clamp(Float.parseFloat(f[1]), 0f, 1f);
                layout[i][1] = clamp(Float.parseFloat(f[2]), 0f, 1f);
                layout[i][2] = clamp(Float.parseFloat(f[3]), CTL_MIN_DP, CTL_MAX_DP);
                layout[i][3] = clamp(Float.parseFloat(f[4]), 0f, 1f);
                layout[i][4] = Float.parseFloat(f[5]) > 0.5f ? 1f : 0f;
            } catch (NumberFormatException ignored) {
            }
        }
    }

    private void resetLayoutToDefaults() {
        boolean left = isLeftHanded();
        for (int i = 0; i < CTL_IDS.length; i++) {
            System.arraycopy(CTL_DEFAULT[i], 0, layout[i], 0, 5);
            if (left && i < 2) layout[i][0] = clamp(1f - layout[i][0], 0f, 1f);
        }
    }

    private void storeLayout() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < CTL_IDS.length; i++) {
            if (sb.length() > 0) sb.append(';');
            sb.append(CTL_IDS[i]).append(',')
                    .append(String.format(java.util.Locale.US, "%.4f", layout[i][0])).append(',')
                    .append(String.format(java.util.Locale.US, "%.4f", layout[i][1])).append(',')
                    .append(String.format(java.util.Locale.US, "%.1f", layout[i][2])).append(',')
                    .append(String.format(java.util.Locale.US, "%.3f", layout[i][3])).append(',')
                    .append(layout[i][4] > 0.5f ? '1' : '0');
        }
        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                .putString(isLeftHanded() ? KEY_TOUCH_LAYOUT_LEFT : KEY_TOUCH_LAYOUT, sb.toString())
                .apply();
    }

    private void applyLayout() {
        if (touchLayer == null) return;
        int w = touchLayer.getWidth(), h = touchLayer.getHeight();
        if (w <= 0 || h <= 0) {
            touchLayer.post(new Runnable() {
                @Override public void run() { applyLayout(); }
            });
            return;
        }
        for (int i = 0; i < CTL_IDS.length; i++) {
            Button b = touchButtons.get(CTL_IDS[i]);
            if (b == null) continue;
            boolean visible = layout[i][4] > 0.5f;
            float alpha = layout[i][3];
            if (editingLayout) {
                // Hidden controls stay visible (dimmed) so they can be placed.
                alpha = Math.max(0.25f, alpha) * (visible ? 1f : 0.35f);
            } else if (!visible) {
                b.setVisibility(View.GONE);
                continue;
            }
            b.setVisibility(View.VISIBLE);
            b.setAlpha(alpha);
            int size = dp(Math.round(layout[i][2]));
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(size, size);
            lp.gravity = Gravity.TOP | Gravity.LEFT;
            lp.leftMargin = Math.round(layout[i][0] * w - size / 2f);
            lp.topMargin = Math.round(layout[i][1] * h - size / 2f);
            b.setLayoutParams(lp);
            boolean sel = editingLayout && CTL_IDS[i].equals(selectedCtl);
            b.setBackground(roundBackground(sel));
        }
    }

    private View.OnTouchListener touchListener(final String id) {
        return new View.OnTouchListener() {
            float downRawX, downRawY;
            boolean longFired;
            final Runnable longPress = new Runnable() {
                @Override public void run() {
                    if (!editingLayout && !menuOpen) {
                        longFired = true;
                        openPortMenu();
                    }
                }
            };

            @Override
            public boolean onTouch(View v, MotionEvent ev) {
                switch (ev.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        if (editingLayout) {
                            selectedCtl = id;
                            refreshEditorPanel();
                            applyLayout();
                            v.setPressed(true);
                            return true;
                        }
                        downRawX = ev.getRawX();
                        downRawY = ev.getRawY();
                        longFired = false;
                        if ("glyph".equals(id) || "esc".equals(id)) {
                            mainHandler.postDelayed(longPress, LONG_PRESS_MS);
                        } else if ("bomb".equals(id)) {
                            tapBomb();
                        } else if ("focus".equals(id)) {
                            setHeld(1, true);
                        } else if ("shot".equals(id)) {
                            setHeld(0, true);
                        }
                        v.setPressed(true);
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        if (editingLayout) {
                            int i = ctlIndex(id);
                            if (i >= 0 && touchLayer != null) {
                                int w = touchLayer.getWidth(), h = touchLayer.getHeight();
                                if (w > 0 && h > 0) {
                                    float dx = (ev.getRawX() - downRawX) / w;
                                    float dy = (ev.getRawY() - downRawY) / h;
                                    if (dx != 0f || dy != 0f) {
                                        layout[i][0] = clamp(layout[i][0] + dx, 0f, 1f);
                                        layout[i][1] = clamp(layout[i][1] + dy, 0f, 1f);
                                        downRawX = ev.getRawX();
                                        downRawY = ev.getRawY();
                                        applyLayout();
                                    }
                                }
                            }
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        v.setPressed(false);
                        if (editingLayout) return true;
                        mainHandler.removeCallbacks(longPress);
                        boolean fired = longFired;
                        if ("focus".equals(id)) {
                            setHeld(1, false);
                        } else if ("shot".equals(id)) {
                            setHeld(0, false);
                        }
                        if (ev.getActionMasked() == MotionEvent.ACTION_UP && !fired
                                && ("glyph".equals(id) || "esc".equals(id))) {
                            tapEsc();
                        }
                        return true;
                    default:
                        return false;
                }
            }
        };
    }

    // ------------------------------------------------------------ port menu

    private void openPortMenu() {
        if (menuOpen || editingLayout) return;
        menuOpen = true;
        setPaused(true);
        showPortMenuDialog();
    }

    private void showPortMenuDialog() {
        final PortText t = PortText.forContext(this);
        portMenu = new AlertDialog.Builder(this)
                .setTitle(t.title)
                .setMessage(t.paused + "\n\nv" + BuildConfig.VERSION_NAME)
                .setPositiveButton(t.resume, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) { closePortMenu(); }
                })
                .setNeutralButton(t.touchEdit, new DialogInterface.OnClickListener() {
                    @Override public void onClick(DialogInterface d, int w) {
                        portMenu = null;
                        enterLayoutEditor();
                    }
                })
                .setOnCancelListener(new DialogInterface.OnCancelListener() {
                    @Override public void onCancel(DialogInterface d) { closePortMenu(); }
                })
                .show();
        portMenu.setCanceledOnTouchOutside(false);
    }

    private void closePortMenu() {
        if (portMenu != null) {
            try {
                portMenu.dismiss();
            } catch (Throwable ignored) {
            }
            portMenu = null;
        }
        if (editingLayout) return;
        if (!menuOpen) return;
        menuOpen = false;
        setPaused(false);
    }

    // ------------------------------------------------------- layout editor

    private void enterLayoutEditor() {
        if (editingLayout) return;
        editingLayout = true;
        selectedCtl = null;
        buildEditorPanel();
        applyLayout();
        refreshEditorPanel();
    }

    /** Leave the editor; saved=false discards the edits. Returns to the port menu. */
    private void exitEditor(boolean save) {
        if (!editingLayout) return;
        if (save) {
            storeLayout();
        } else {
            loadLayout();
        }
        editingLayout = false;
        selectedCtl = null;
        if (editorPanel != null && touchLayer != null) touchLayer.removeView(editorPanel);
        editorPanel = null;
        editorDetail = null;
        editorHint = null;
        editorName = null;
        editorShow = null;
        editorSize = null;
        editorOpacity = null;
        applyLayout();
        showPortMenuDialog();
    }

    private Button smallButton(String label) {
        Button b = new Button(this);
        b.setAllCaps(false);
        b.setText(label);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        b.setPadding(dp(6), 0, dp(6), 0);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dp(36));
        lp.rightMargin = dp(6);
        b.setLayoutParams(lp);
        return b;
    }

    private LinearLayout sliderRow(String label, SeekBar bar) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView name = new TextView(this);
        name.setText(label);
        name.setTextColor(0xFFDDDDDD);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        name.setLayoutParams(new LinearLayout.LayoutParams(dp(64), LinearLayout.LayoutParams.WRAP_CONTENT));
        row.addView(name);
        bar.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(bar);
        return row;
    }

    private void buildEditorPanel() {
        final PortText t = PortText.forContext(this);
        editorPanel = new LinearLayout(this);
        editorPanel.setOrientation(LinearLayout.VERTICAL);
        editorPanel.setBackgroundColor(0xE6141414);
        int pad = dp(8);
        editorPanel.setPadding(pad, pad, pad, pad);
        editorPanel.setClickable(true);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.BOTTOM;
        editorPanel.setLayoutParams(lp);

        editorHint = new TextView(this);
        editorHint.setText(t.hint);
        editorHint.setTextColor(0xFFDDDDDD);
        editorHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        editorPanel.addView(editorHint);

        editorDetail = new LinearLayout(this);
        editorDetail.setOrientation(LinearLayout.VERTICAL);
        editorPanel.addView(editorDetail);

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        row1.setGravity(Gravity.CENTER_VERTICAL);
        editorName = new TextView(this);
        editorName.setTextColor(0xFFFFFFFF);
        editorName.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        editorName.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row1.addView(editorName);
        editorShow = new CheckBox(this);
        editorShow.setText(t.show);
        editorShow.setTextColor(0xFFDDDDDD);
        editorShow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        row1.addView(editorShow);
        editorDetail.addView(row1);

        editorSize = new SeekBar(this);
        editorSize.setMax(Math.round(CTL_MAX_DP - CTL_MIN_DP));
        editorDetail.addView(sliderRow(t.size, editorSize));

        editorOpacity = new SeekBar(this);
        editorOpacity.setMax(100);
        editorDetail.addView(sliderRow(t.opacity, editorOpacity));

        editorShow.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(android.widget.CompoundButton v, boolean checked) {
                if (fillingPanel) return;
                int i = ctlIndex(selectedCtl);
                if (i < 0) return;
                layout[i][4] = checked ? 1f : 0f;
                applyLayout();
            }
        });
        editorSize.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (fillingPanel) return;
                int i = ctlIndex(selectedCtl);
                if (i < 0) return;
                layout[i][2] = CTL_MIN_DP + progress;
                applyLayout();
            }
            @Override public void onStartTrackingTouch(SeekBar bar) { }
            @Override public void onStopTrackingTouch(SeekBar bar) { }
        });
        editorOpacity.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (fillingPanel) return;
                int i = ctlIndex(selectedCtl);
                if (i < 0) return;
                layout[i][3] = progress / 100f;
                applyLayout();
            }
            @Override public void onStartTrackingTouch(SeekBar bar) { }
            @Override public void onStopTrackingTouch(SeekBar bar) { }
        });

        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        row2.setGravity(Gravity.CENTER_VERTICAL);
        Button reset = smallButton(t.reset);
        reset.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                resetLayoutToDefaults();
                selectedCtl = null;
                applyLayout();
                refreshEditorPanel();
            }
        });
        Button cancel = smallButton(t.cancel);
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { exitEditor(false); }
        });
        Button save = smallButton(t.save);
        save.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { exitEditor(true); }
        });
        row2.addView(reset);
        row2.addView(cancel);
        row2.addView(save);
        editorPanel.addView(row2);

        touchLayer.addView(editorPanel);
    }

    private void refreshEditorPanel() {
        if (editorPanel == null) return;
        fillingPanel = true;
        try {
            int i = ctlIndex(selectedCtl);
            if (i < 0 || !editingLayout) {
                editorDetail.setVisibility(View.GONE);
                editorHint.setVisibility(View.VISIBLE);
            } else {
                editorHint.setVisibility(View.GONE);
                editorDetail.setVisibility(View.VISIBLE);
                editorName.setText(ctlLabel(selectedCtl));
                editorShow.setChecked(layout[i][4] > 0.5f);
                editorSize.setProgress(Math.round(layout[i][2] - CTL_MIN_DP));
                editorOpacity.setProgress(Math.round(layout[i][3] * 100f));
            }
        } finally {
            fillingPanel = false;
        }
    }

    // ---------------------------------------------------------- lifecycle/keys

    /**
     * Called from the native thread when the game loop ends (SDL_main returns).
     * finish() must run on the UI thread.
     */
    public void requestFinish() {
        runOnUiThread(new Runnable() {
            @Override public void run() { finish(); }
        });
    }

    /**
     * Called from the native thread when startup fails (missing th10.dat, no GL
     * context, ...). Shows the reason and leaves a couple of seconds for it to be
     * read before the activity closes; the same text is in logcat under "th10".
     */
    public void showErrorAndFinish(final String message) {
        runOnUiThread(new Runnable() {
            @Override public void run() {
                Toast.makeText(GameActivity.this, message, Toast.LENGTH_LONG).show();
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                    @Override public void run() { finish(); }
                }, 2500);
            }
        });
    }

    /** Back: steps out of the editor / port menu, otherwise the game's Escape. */
    private void handleBack() {
        if (editingLayout) {
            exitEditor(false);
        } else if (menuOpen) {
            closePortMenu();
        } else {
            tapEsc();
        }
    }

    @Override
    public void onBackPressed() {
        handleBack();
    }

    /**
     * SDL's SurfaceView consumes KEYCODE_BACK before the activity sees it, so
     * {@link #onBackPressed()} alone never runs. Intercept the key on the way in
     * and turn it into the game's Escape (or leave the port menu / editor).
     */
    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (event.getKeyCode() == KeyEvent.KEYCODE_BACK) {
            if (event.getAction() == KeyEvent.ACTION_UP) handleBack();
            return true;
        }
        return super.dispatchKeyEvent(event);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
