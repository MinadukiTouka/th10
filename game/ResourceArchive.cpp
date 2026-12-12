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
ArchiveEntry* ResourceArchive::find(const char* name) const noexcept {
    if(!entries)return nullptr;
    for(i32 i=0;i<count;++i)if(name_equal(entries[i].name,name))return entries+i;
    if(Language::traditional){
        char mapped[64];
        if(traditional_name(name,mapped,sizeof(mapped)))for(i32 i=0;i<count;++i)if(name_equal(entries[i].name,mapped))return entries+i;
    }
    return nullptr;
}
u32 ResourceArchive::size(const char* name) const noexcept {const auto* entry=find(name);return entry?entry->size:0;}
u8* ResourceArchive::read(const char* name,u8* output,ArchiveEnvironment& env){
    if(!stream)return nullptr;auto* entry=find(name);if(!entry)return nullptr;
    const u32 length=entry[1].offset-entry->offset,capacity=entry->size;
    u8* bytes=length==capacity&&output?output:env.allocate_bytes(length);if(!bytes)return nullptr;
    if(!env.seek(stream,entry->offset)||!env.read(stream,bytes,length)){env.release_bytes(bytes);return nullptr;}
    u8 key=0;for(const char* p=entry->name;*p;++p)key=static_cast<u8>(key+static_cast<u8>(*p));
    env.decrypt(bytes,length,env.ciphers[key&7]);
    u8* result=length==capacity?bytes:env.decompress(bytes,length,output,capacity);
    if(bytes!=output)env.release_bytes(bytes);return result;
}
}
