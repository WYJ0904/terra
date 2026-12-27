package terra;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Interval;
import net.minecraft.world.level.levelgen.densityfunction.*;

/** Keep point queries (including structure height checks) and chunk sampling identical. */
public record Relief(DensityFunction base, boolean wonder) implements DensityFunction {
    static final MapCodec<Relief> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
        DensityFunction.CODEC.fieldOf("base").forGetter(Relief::base),
        Codec.BOOL.fieldOf("wonder").forGetter(Relief::wonder)).apply(i, Relief::new));
    public MapCodec<Relief> codec() { return CODEC; }
    public int domainAxes() { return ALL_AXES; }
    public Interval range() { return Interval.encapsulating(base.range(), Interval.ofSymmetric(1)); }
    public DensityFunction rewriteChildren(DfRewriteRule r) {
        var b = r.rewrite(base);
        return b == base ? this : new Relief(b, wonder);
    }
    public DensitySampler compileSampler(CompileContext ctx) {
        var original = base.compileSampler(ctx);
        Landscape land = new Landscape(ctx.createRandom(Terra.FIELD).nextLong(), wonder);
        return new DensitySampler() {
            public float sampleValue(SamplerContext c,int x,int y,int z) {
                return land.at(x,z).apply(y, original.sampleValue(c,x,y,z));
            }
            public void sampleVolume(SamplerContext c, DensityBuffer buf, DensityVolume v) {
                original.sampleVolume(c,buf,v);
                int i=0;
                for(int x=0;x<v.sizeX();x++) for(int z=0;z<v.sizeZ();z++) {
                    var col=land.at(v.blockX(x),v.blockZ(z));
                    for(int y=0;y<v.sizeY();y++,i++) buf.set(i,col.apply(v.blockY(y),buf.get(i)));
                }
            }
        };
    }
}
