package terra.mixin;

import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.blending.Blender;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import terra.*;

@Mixin(NoiseBasedChunkGenerator.class)
abstract class SurfaceHook {
    @Inject(method="buildTerrain(Lnet/minecraft/world/level/chunk/ChunkAccess;Lnet/minecraft/world/level/levelgen/blending/Blender;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/server/level/WorldGenRegion;Ljava/util/Set;Lnet/minecraft/world/level/levelgen/NoiseSettings;)Lnet/minecraft/world/level/chunk/ChunkAccess;",at=@At("RETURN"))
    private void finishRelief(ChunkAccess chunk, Blender blender, RandomState random, StructureManager structures,
            WorldGenRegion region, Set<?> biomes, NoiseSettings settings, CallbackInfoReturnable<ChunkAccess> cir) {
        var key=((NoiseBasedChunkGenerator)(Object)this).generatorSettings();
        boolean wonder=key.is(Identifier.parse("terra_relief:wonder"));
        if(!wonder && !key.is(Identifier.parse("terra_relief:real"))) return;
        long seed=new XoroshiroRandomSource(random.seed()).forkPositional().fromHashOf(Terra.FIELD).nextLong();
        Finish.apply(chunk,new Landscape(seed,wonder));
    }
}
