package dev.ellireese.wayfarer;

import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(Wayfarer.MOD_ID)
public final class Wayfarer {
    public static final String MOD_ID = "wayfarer";

    public Wayfarer(IEventBus bus) {
        WayfarerConfig.load(net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get());
        WayfarerAttachments.register(bus);
        WayfarerEffects.register(bus);
        WayfarerPotions.register(bus);
        WayfarerEvents.register();
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
