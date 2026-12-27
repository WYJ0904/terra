"""Build against the locally installed, unobfuscated 26.4.1 client. No downloads."""
from pathlib import Path
import json, os, subprocess, zipfile, shutil
root=Path(__file__).resolve().parent
mc=Path(os.environ['APPDATA'])/'.minecraft'
version='26.4.1-Fabric 0.20.1'
instance=Path(os.environ.get('TERRA_INSTANCE',mc/'versions'/version))
java=Path(os.environ.get('TERRA_JDK',mc/'runtime/java-runtime-epsilon'))/'bin'
config=json.loads((instance/(instance.name+'.json')).read_text(encoding='utf-8-sig'))
client=instance/(instance.name+'.jar')
def classpath():
    libs=[]
    for item in config['libraries']:
        parts=item['name'].split(':')
        if len(parts)>3 and parts[3]!='natives-windows': continue
        group,name,v=parts[:3]
        f=mc/'libraries'/group.replace('.','/')/name/v/('-'.join(parts[1:])+'.jar')
        if f.is_file(): libs.append(f)
        elif 'rules' not in item: print('Missing:',f)
    return os.pathsep.join(str(x) for x in [*libs,client])
def build(lab=False):
    module='lab' if lab else 'terra'
    dest=root/'build'/module
    if dest.exists(): shutil.rmtree(dest)
    dest.mkdir(parents=True)
    cp=classpath()+os.pathsep+str(root/'build/terra')
    subprocess.run([java/'javac.exe','--release','25','-encoding','UTF-8','-proc:none','-d',dest,'-classpath',cp,*sorted((root/module).glob('*.java'))],check=True)
    def put(path,data):
        f=dest/path
        f.parent.mkdir(parents=True,exist_ok=True)
        f.write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    if lab:
        put('fabric.mod.json',dict(schemaVersion=1,id='terra_lab',name='Terra private capture',version='1.0.0',environment='client',mixins=['lab.mixins.json']))
        put('lab.mixins.json',{'required':True,'package':'lab.mixin','compatibilityLevel':'JAVA_25','client':['FrameHook','TimerHook'],'injectors':{'defaultRequire':1}})
    else:
        put('fabric.mod.json',dict(schemaVersion=1,id='terra_relief',name='Terra | Relief',version='1.0.0',environment='*',entrypoints={'main':['terra.Terra']},mixins=['relief.mixins.json'],depends={'java':'>=25','minecraft':'=26.4.1','fabricloader':'>=0.20.1'}))
        put('relief.mixins.json',{'required':True,'package':'terra.mixin','compatibilityLevel':'JAVA_25','mixins':['SurfaceHook'],'injectors':{'defaultRequire':1}})
        with zipfile.ZipFile(client) as z:
            assert json.loads(z.read('version.json'))['id']=='26.4.1'
            # Inherit the stock overworld climate router, water settings and dimension references.
            settings=json.loads(z.read('data/minecraft/worldgen/noise_settings/overworld.json'))
            preset=json.loads(z.read('data/minecraft/worldgen/world_preset/normal.json'))
        for name in ('real','wonder'):
            preset['dimensions']['minecraft:overworld']['generator']['settings']='terra_relief:'+name
            settings['noise_router']['final_density']={'type':'terra_relief:relief','base':'minecraft:overworld/final_density','wonder':name=='wonder'}
            put('data/terra_relief/worldgen/world_preset/'+name+'.json',preset)
            put('data/terra_relief/worldgen/noise_settings/'+name+'.json',settings)
        put('data/minecraft/tags/worldgen/world_preset/normal.json',dict(replace=False,values=['terra_relief:real','terra_relief:wonder']))
        for lang,names in [('zh_cn',['Terra · 写实世界','Terra · 奇观世界']),('en_us',['Terra · Highlands','Terra · Wonders'])]:
            put('assets/terra_relief/lang/'+lang+'.json',{'generator.terra_relief.'+k:v for k,v in zip(('real','wonder'),names)})
    output=root/'build'/('TerraLab.jar' if lab else 'Terra-1.0.0+mc26.4.1.jar')
    with zipfile.ZipFile(output,'w',zipfile.ZIP_DEFLATED) as z:
        for f in sorted(dest.rglob('*')):
            if f.is_file():
                info=zipfile.ZipInfo(f.relative_to(dest).as_posix())
                z.writestr(info,f.read_bytes(),compress_type=zipfile.ZIP_DEFLATED)
    print(output)
if __name__=='__main__':
    import sys
    build()
    if '--lab' in sys.argv: build(True)
