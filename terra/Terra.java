package terra;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public final class Terra implements ModInitializer {
    public static final Identifier FIELD = Identifier.parse("terra_relief:relief");
    public void onInitialize() {
        Registry.register(BuiltInRegistries.DENSITY_FUNCTION_TYPE, FIELD, Relief.CODEC);
    }
}
