package terra;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.chunk.ChunkAccess;
import static net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG;
import static java.lang.Math.*;

/** Local material pass before decoration. No neighbour loads or cross-chunk writes. */
public final class Finish {
    public static void apply(ChunkAccess c,Landscape land) {
        int x0=c.getPos().getMinBlockX(),z0=c.getPos().getMinBlockZ();
        var p=new BlockPos.MutableBlockPos();
        for(int x=x0;x<x0+16;x++) for(int z=z0;z<z0+16;z++) {
            int top=c.getHeight(WORLD_SURFACE_WG,x,z);
            if(!land.wonder() && top<157) continue;
            var col=land.at(x,z);
            boolean island=col.high()>col.low() && top>=col.low()-1 && top<=col.high()+1;
            if(top>col.snow() && !island && col.grain()>-.84) {
                int thickness=1+(int)min(5,(top-col.snow())*.09);
                for(int h=0;h<thickness;h++){
                    p.set(x,top-h,z);
                    if(!c.getBlockState(p).isSolid()) break;
                    c.setBlockState(p,Blocks.SNOW_BLOCK.defaultBlockState());
                }
            }
            if(!land.wonder()) continue;
            var a=land.island(floorDiv(x,304),floorDiv(z,304));
            if(island) {
                p.set(x,top,z);
                if(c.getBlockState(p).is(Blocks.STONE)) c.setBlockState(p,Blocks.GRASS_BLOCK.defaultBlockState());
            }
            // A variable-width spring follows the southern rim of selected sky basins.
            if(a.spring() && abs(x-a.x())<=(a.radius()>50?3:1) && z>a.z()+a.rz()*.64 && z<a.z()+a.rz()*1.32) {
                int edge=a.z()+(int)(a.rz()*.64);
                while(edge<a.z()+a.rz()*1.3 && land.at(x,edge).high()>0) edge++;
                if(z==edge-1 && island && top>a.y()-10) {
                    c.setBlockState(p.set(x,top,z),Blocks.WATER.defaultBlockState());
                    c.markPosForPostProcessing(p.immutable());
                }
                if(z==edge && top<a.y()-15) {
                    int lip=(int)land.at(x,z-1).high();
                    if(lip<a.y()-10) continue;
                    for(int y=lip;y>top;y--) {
                        p.set(x,y,z);
                        c.setBlockState(p,Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL, y==lip?1:8));
                        if(y==lip || y==top+1) c.markPosForPostProcessing(p.immutable());
                    }
                }
            }
            // Small skylight-like mineral seams in the cave roof.
            if(col.ceiling()-col.floor()>18 && col.grain()>.53) {
                for(int y=(int)col.ceiling()-5;y<=col.ceiling()+6;y++) {
                    if(c.getBlockState(p.set(x,y-1,z)).isAir() && c.getBlockState(p.set(x,y,z)).is(Blocks.STONE)){
                        c.setBlockState(p,(col.grain()>.72?Blocks.GLOWSTONE:Blocks.CALCITE).defaultBlockState());
                        break;
                    }
                }
            }
        }
    }
}
