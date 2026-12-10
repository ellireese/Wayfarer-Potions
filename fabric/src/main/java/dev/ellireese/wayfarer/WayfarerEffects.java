package dev.ellireese.wayfarer;

import dev.ellireese.wayfarer.effect.WarpEffect;
import dev.ellireese.wayfarer.effect.WanderlustEffect;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;

public final class WayfarerEffects {
    public static final Holder<MobEffect> RETURNING = register("returning",
            new WarpEffect(0x20e4c4, Waypoint.LAST_DEATH, "wayfarer.message.no_death", "wayfarer.countdown.returning"));
    public static final Holder<MobEffect> HOME = register("home",
            new WarpEffect(0xff8655, Waypoint.LAST_BED, "wayfarer.message.no_bed", "wayfarer.countdown.home"));
    public static final Holder<MobEffect> WANDERLUST = register("wanderlust", new WanderlustEffect());

    private WayfarerEffects() {}

    private static Holder<MobEffect> register(String name, MobEffect effect) {
        return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, Wayfarer.id(name), effect);
    }

    public static void init() {}
}
