package dev.ellireese.wayfarer.effect;

import dev.ellireese.wayfarer.Waypoints;
import dev.ellireese.wayfarer.WayfarerAttachments;
import dev.ellireese.wayfarer.WayfarerConfig;
import dev.ellireese.wayfarer.Waypoint;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import java.util.List;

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
        var potion = waypoint == Waypoint.LAST_BED ? WayfarerConfig.Potion.HOME : WayfarerConfig.Potion.RETURNING;
        if (!WayfarerConfig.enabled(potion)) {
            return false;
        }
        if (!(entity instanceof ServerPlayer player) || !canTravel(potion, player)) {
            return false;
        }
        if (Waypoints.has(player, this.waypoint)) {
            TeleportCountdown.start(player, this.countdownKey, target -> {
                if (canTravel(potion, target)) {
                    Waypoints.warpTo(target.level(), target, this.waypoint, this.missingMessageKey);
                }
            });
        } else {
            Waypoints.warpTo(level, entity, this.waypoint, this.missingMessageKey);
        }

        return false;
    }

    private static boolean canTravel(WayfarerConfig.Potion potion, ServerPlayer player) {
        if (WayfarerConfig.blockedIn(potion, player.level())) {
            player.sendSystemMessage(Component.translatable("wayfarer.message.dimension_disabled"));
            return false;
        }
        return true;
    }

    public static void splashHome(ServerPlayer thrower, List<ServerPlayer> players) {
        var bed = thrower == null ? null : WayfarerAttachments.get(thrower, Waypoint.LAST_BED);
        for (var player : players) {
            if (!canTravel(WayfarerConfig.Potion.HOME, player)) {
                continue;
            }
            if (bed == null) {
                player.sendSystemMessage(Component.translatable("wayfarer.splash.home_missing"));
                continue;
            }
            var origin = player.level();
            TeleportCountdown.start(player, "wayfarer.countdown.splash_home", target -> {
                if (target.level() == origin && canTravel(WayfarerConfig.Potion.HOME, target)) {
                    Waypoints.warpTo(origin, target, bed, "wayfarer.splash.home_missing");
                }
            });
        }
    }

    @Override
    public void applyInstantaneousEffect(ServerLevel level, Entity source, Entity indirectSource, LivingEntity target, int amplifier, double strength) {
        this.applyEffectTick(level, target, amplifier);
    }
}
