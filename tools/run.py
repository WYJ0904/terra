import sys,os,subprocess,shutil,uuid
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
from build import *
run=Path.cwd()/sys.argv[1]
run.mkdir(exist_ok=False)
for name in ('mods','config','frames','shaderpacks'): (run/name).mkdir()
for f in (instance/'mods').glob('*.jar'):
    if any(key in f.name for key in ('sodium-fabric-0.9.4','iris-fabric-1.12.5','fabric-api-0.170.0')):shutil.copy(f,run/'mods')
for f in (root/'build').glob('*.jar'):shutil.copy(f,run/'mods')
shutil.copy(instance/'shaderpacks/Littoral-4.0.zip',run/'shaderpacks')
(run/'config/iris.properties').write_text('enableShaders=true\nshaderPack=Littoral-4.0.zip\nmaxShadowRenderDistance=12\ndisableUpdateMessage=true\n')
settings=dict(graphicsPreset='"custom"',version=5141,fullscreen='false',renderDistance=sys.argv[4],simulationDistance=5,enableVsync='false',maxFps=90,pauseOnLostFocus='false',soundCategory_master=0.0,soundCategory_music=0.0,lang='en_us',onboardAccessibility='false',tutorialStep='none',joinedFirstServer='true',showAutosaveIndicator='false',fov=-0.075,renderClouds='"false"',telemetryOptInExtra='false',chunkSectionFadeInTime=0.15)
(run/'options.txt').write_text(''.join(f'{k}:{v}\n' for k,v in settings.items()))
(run/'cue').write_text('new '+' '.join(sys.argv[2:4]))
args=['-Dstudio.view='+sys.argv[4],'-Xms512m','-Xmx3328m','-XX:ActiveProcessorCount=6','-XX:+UseG1GC','--enable-native-access=ALL-UNNAMED','-Dfile.encoding=UTF-8','-cp',classpath(),config['mainClass'],'--gameDir',str(run),'--assetsDir',str(mc/'assets'),'--assetIndex',config['assetIndex']['id'],'--version','26.4.1','--username','TerraSurvey','--uuid','4821e8e835654c98862bb86083b9c600','--accessToken','0','--userType','legacy','--width','1920','--height','1080']
(run/'args').write_text('\n'.join('"'+a.replace('\\','/')+'"' for a in args))
with open(run/'console.log','wb') as log:
    p=subprocess.Popen([java/'javaw.exe','@args'],cwd=run,stdout=log,stderr=subprocess.STDOUT)
    (run/'pid').write_text(str(p.pid))
    sys.exit(p.wait())
