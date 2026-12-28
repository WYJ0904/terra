from pathlib import Path
from hashlib import sha256
from zipfile import ZipFile, ZipInfo, ZIP_DEFLATED
import os
import json

ROOT = Path(__file__).resolve().parent
VERSION = '26.4.1-Fabric 0.20.1'
CLIENT_SHA = '32a48281531d930e37901a7dda4bfa945f4ad92cbd3bd00308bfcc63a52809a1'
JAR = 'Terra-1.0.0+mc26.4.1.jar'


def worldgen(client):
    with ZipFile(client) as z:
        if json.loads(z.read('version.json'))['id'] != '26.4.1':
            raise ValueError('Minecraft Java 26.4.1 required')
        settings = json.loads(z.read('data/minecraft/worldgen/noise_settings/overworld.json'))
        preset = json.loads(z.read('data/minecraft/worldgen/world_preset/normal.json'))
    for name in ('real', 'wonder'):
        preset['dimensions']['minecraft:overworld']['generator']['settings'] = 'terra_relief:' + name
        settings['noise_router']['final_density'] = {
            'type': 'terra_relief:relief',
            'base': 'minecraft:overworld/final_density',
            'wonder': name == 'wonder',
        }
        for category, data in [('world_preset', preset), ('noise_settings', settings)]:
            path = f'data/terra_relief/worldgen/{category}/{name}.json'
            yield path, (json.dumps(data, ensure_ascii=False, indent=2) + '\n').replace('\n', '\r\n').encode('utf8')


def write_jar(path, files, mode='w'):
    with ZipFile(path, mode) as z:
        for name, data in sorted(files.items(), key=lambda item: Path(item[0])):
            z.writestr(ZipInfo(name), data, compress_type=ZIP_DEFLATED)


if __name__ == '__main__':
    instance = Path(os.environ.get('TERRA_INSTANCE', Path(os.environ['APPDATA']) / '.minecraft/versions' / VERSION))
    client = instance / (instance.name + '.jar')
    if sha256(client.read_bytes()).hexdigest() != CLIENT_SHA:
        raise SystemExit('Expected the original 26.4.1 client JAR. Check TERRA_INSTANCE.')
    with ZipFile(ROOT / 'terra-core.bin') as z:
        entries = {name: z.read(name) for name in z.namelist()}
    entries.update(worldgen(client))
    write_jar(ROOT / JAR, entries, 'x')
    print('Created', ROOT / JAR)
