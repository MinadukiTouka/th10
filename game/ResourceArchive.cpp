#include "ResourceArchive.hpp"
namespace th10 {
bool ResourceArchive::name_equal(const char* first,const char* second) noexcept {
    for(;;){u8 a=*first++,b=*second++;if(a>='A'&&a<='Z')a+=32;if(b>='A'&&b<='Z')b+=32;if(a!=b)return false;if(!a)return true;}
}
// Traditional Chinese uses .mst for the message files and .ant for the replaced
// images (the Chinese release keeps both variants in one archive). Returns false
// when the name does not have a traditional spelling or does not fit in the
// caller's buffer.
static bool traditional_name(const char* name,char* output,std::size_t capacity) noexcept {
    struct Mapping {const char* from;const char* to;};
    static constexpr Mapping mappings[]={{"msg","mst"},{"anm","ant"}};
    const std::size_t length=std::strlen(name);
    for(const auto& mapping:mappings){
        const std::size_t extension=std::strlen(mapping.from);
        if(length<extension||length+1>capacity)continue;
        if(!ResourceArchive::name_equal(name+length-extension,mapping.from))continue;
        std::memcpy(output,name,length-extension);
        std::memcpy(output+length-extension,mapping.to,extension);
        output[length]=0;
        return true;
    }
    return false;
}
namespace {
ArchiveEntry* search_entries(ArchiveEntry* entries,i32 count,const char* name) noexcept {
    for(i32 i=0;i<count;++i)if(ResourceArchive::name_equal(entries[i].name,name))return entries+i;
    return nullptr;
}
// When a language pack is loaded the archive chain is [base, language pack];
// the pack holds only the entries that differ. Traditional Chinese additionally
// prefers the .mst/.ant spelling over the simplified name in the same chain.
ArchiveEntry* lookup(ArchiveEntry* entries,i32 count,const char* name) noexcept {
    if(!entries)return nullptr;
    if(Language::traditional){
        char mapped[64];
        if(traditional_name(name,mapped,sizeof(mapped)))if(auto* hit=search_entries(entries,count,mapped))return hit;
    }
    return search_entries(entries,count,name);
}
}
ArchiveEntry* ResourceArchive::find(const char* name) const noexcept {
    if(auto* hit=lookup(entries,count,name))return hit;
    return fallback?fallback->find(name):nullptr;
}
u32 ResourceArchive::size(const char* name) const noexcept {
    if(const auto* entry=lookup(entries,count,name))return entry->size;
    return fallback?fallback->size(name):0;
}
u8* ResourceArchive::read(const char* name,u8* output,ArchiveEnvironment& env){
    if(!stream)return nullptr;
    auto* entry=lookup(entries,count,name);
    if(!entry)return fallback?fallback->read(name,output,env):nullptr;
    const u32 length=entry[1].offset-entry->offset,capacity=entry->size;
    u8* bytes=length==capacity&&output?output:env.allocate_bytes(length);if(!bytes)return nullptr;
    if(!env.seek(stream,entry->offset)||!env.read(stream,bytes,length)){env.release_bytes(bytes);return nullptr;}
    u8 key=0;for(const char* p=entry->name;*p;++p)key=static_cast<u8>(key+static_cast<u8>(*p));
    env.decrypt(bytes,length,env.ciphers[key&7]);
    u8* result=length==capacity?bytes:env.decompress(bytes,length,output,capacity);
    if(bytes!=output)env.release_bytes(bytes);return result;
}
}
