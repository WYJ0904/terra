package lab.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.Minecraft;
import lab.Studio;
@Mixin(Minecraft.class)
abstract class FrameHook {
    @Inject(method="runTick",at=@At("RETURN"))
    private void checkStudio(boolean tick,CallbackInfo ci){ Studio.tick((Minecraft)(Object)this); }
    @Inject(method="renderFrame",at=@At("RETURN"))
    private void readFrame(boolean tick,CallbackInfo ci){ Studio.capture((Minecraft)(Object)this); }
}
