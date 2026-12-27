from pathlib import Path
import os,time,sys,subprocess
os.chdir('final01')
def send(s):
    while Path('cue').exists(): time.sleep(.1)
    Path('next').write_text(s)
    Path('next').rename('cue')
    print(s,flush=True)
    while Path('cue').exists(): time.sleep(.1)
def wait(key):
    for _ in range(900):
        if Path('studio.log').exists() and key in Path('studio.log').read_text():return
        time.sleep(.3)
    raise IOError(key)
for line in sys.argv[1:]:
    if line.startswith('!'):send(line[1:]);time.sleep(.5)
    elif line.startswith('~'):time.sleep(float(line[1:]))
    elif line.startswith('?'):wait(line[1:])
    else:
        name,x,y,z,yaw,pitch,t,delay,*other=line.split()
        extra=';'+other[0].replace('_',' ') if other else ''
        send(f'cmd time set {t};tp @a {x} {y} {z} {yaw} {pitch}'+extra)
        time.sleep(float(delay))
        send(f'shot {name}')
        time.sleep(1)
        if name.startswith('V'):
            send(f'movie {name} 108 24 {yaw} 0.129 {pitch}')
            for _ in range(240):
                if Path('frames/'+name+'0107.raw').exists():break
                time.sleep(.2)
            time.sleep(.4)
            subprocess.run(['ffmpeg','-loglevel','error','-y','-f','image2','-framerate','24','-video_size','1920x1080','-pixel_format','rgba','-vcodec','rawvideo','-i','frames/'+name+'%04d.raw','-vcodec','libx264','-threads','4','-preset','veryfast','-crf','16','-pix_fmt','yuv420p',name+'.mp4'],check=True)

