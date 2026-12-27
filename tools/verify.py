"""Read only the TerraLab region files saved by the private capture client."""
from pathlib import Path
import zlib,struct,json,sys,statistics
def read_maps(world):
    maps={}
    for f in (world/'dimensions/minecraft/overworld/region').glob('*.mca'):
        _,rx,rz,_=f.name.split('.')
        data=f.read_bytes()
        for i in range(1024):
            a=int.from_bytes(data[i*4:i*4+3])*4096
            if not a:continue
            count,codec=struct.unpack_from('>IB',data,a)
            assert codec==2
            raw=zlib.decompress(data[a+5:a+4+count])
            tag=b'\x0c\x00\rWORLD_SURFACE\x00\x00\x00%'
            if tag not in raw:continue
            longs=struct.unpack_from('>37Q',raw,raw.index(tag)+len(tag))
            x,z=int(rx)*32+i%32,int(rz)*32+i//32
            h=[((longs[j//7]>>(j%7*9))&511)-65 for j in range(256)]
            assert min(h)>=-64 and max(h)<320,(world,x,z,min(h),max(h))
            maps[x,z]=h
    return maps
def check(world):
    tiles=read_maps(world)
    inside=[];edge=[]
    for (x,z),h in tiles.items():
        for j,y in enumerate(h):
            if j%16!=15:inside.append(abs(y-h[j+1]))
            elif (x+1,z) in tiles:edge.append(abs(y-tiles[x+1,z][j-15]))
            if j<240:inside.append(abs(y-h[j+16]))
            elif (x,z+1) in tiles:edge.append(abs(y-tiles[x,z+1][j-240]))
    def stats(d):
        return dict(n=len(d),mean=round(statistics.mean(d),3),p95=sorted(d)[int(.95*len(d))],max=max(d))
    return dict(world=world.name,chunks=len(tiles),minimum=min(map(min,tiles.values())),maximum=max(map(max,tiles.values())),interior=stats(inside),boundary=stats(edge))
if __name__=='__main__':
    for world in Path(sys.argv[1],'saves').glob('TerraLab_*'):
        if not (world/'session.lock').exists() or (world/'level.dat').exists():
            print(json.dumps(check(world)))
