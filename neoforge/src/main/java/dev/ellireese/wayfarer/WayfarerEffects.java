package dev.ellireese.wayfarer;

import dev.ellireese.wayfarer.effect.WarpEffect;
import dev.ellireese.wayfarer.effect.WanderlustEffect;
import net.minecraft.core.Holder;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.world.effect.MobEffect;

public final class WayfarerEffects {
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, Wayfarer.MOD_ID);

    public static final Holder<MobEffect> RETURNING = register("returning",
            () -> new WarpEffect(0x20e4c4, Waypoint.LAST_DEATH, "wayfarer.message.no_death", "wayfarer.countdown.returning"));
    public static final Holder<MobEffect> HOME = register("home",
            () -> new WarpEffect(0xff8655, Waypoint.LAST_BED, "wayfarer.message.no_bed", "wayfarer.countdown.home"));
    public static final Holder<MobEffect> WANDERLUST = register("wanderlust", WanderlustEffect::new);

    private WayfarerEffects() {}

    private static Holder<MobEffect> register(String name, Supplier<MobEffect> effect) {
        return EFFECTS.register(name, effect);
    }

    public static void register(IEventBus bus) {
        EFFECTS.register(bus);
    }
}
