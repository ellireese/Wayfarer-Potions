package dev.ellireese.wayfarer.effect;

import dev.ellireese.wayfarer.Waypoints;
import dev.ellireese.wayfarer.Waypoint;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public final class WarpEffect extends MobEffect {
    private final Waypoint waypoint;
    private final String missingMessageKey;
    private final String countdownKey;

    public WarpEffect(int color, Waypoint waypoint, String missingMessageKey, String countdownKey) {
        super(MobEffectCategory.BENEFICIAL, color);
        this.waypoint = waypoint;
        this.missingMessageKey = missingMessageKey;
        this.countdownKey = countdownKey;
    }

    @Override
    public boolean isInstantaneous() {
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        if (entity instanceof ServerPlayer player && Waypoints.has(player, this.waypoint)) {
            TeleportCountdown.start(player, this.countdownKey, target -> Waypoints.warpTo(target.level(), target, this.waypoint, this.missingMessageKey));
        } else {
            Waypoints.warpTo(level, entity, this.waypoint, this.missingMessageKey);
        }

        return false;
    }

    @Override
    public void applyInstantaneousEffect(ServerLevel level, Entity source, Entity indirectSource, LivingEntity target, int amplifier, double strength) {
        this.applyEffectTick(level, target, amplifier);
    }
}
