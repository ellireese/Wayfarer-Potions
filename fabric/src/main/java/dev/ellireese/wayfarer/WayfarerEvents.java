package dev.ellireese.wayfarer;

import dev.ellireese.wayfarer.effect.TeleportCountdown;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;

final class WayfarerEvents {
    private WayfarerEvents() {}

    static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, lookup, environment) -> FriendshipRequests.registerCommands(dispatcher));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            TeleportCountdown.disconnect(handler.player);
            FriendshipRequests.disconnect(handler.player);
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            TeleportCountdown.tick(server);
            FriendshipRequests.tick(server);
        });
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof ServerPlayer player) {
                Waypoints.record(player, Waypoint.LAST_DEATH);
                PlayerHeads.drop(player, source);
            }
        });
        EntitySleepEvents.ALLOW_SETTING_SPAWN.register((entity, position) -> {
            if (entity instanceof ServerPlayer player) {
                Waypoints.record(player, Waypoint.LAST_BED, position);
            }
            return true;
        });
        UseItemCallback.EVENT.register((entity, level, hand) -> {
            if (!(entity instanceof ServerPlayer player)) {
                return InteractionResult.PASS;
            }
            var stack = player.getItemInHand(hand);
            if (WayfarerConfig.isDisabled(stack)) {
                player.sendSystemMessage(Component.translatable("wayfarer.message.disabled"));
                return InteractionResult.FAIL;
            }
            if (WayfarerConfig.blockedIn(WayfarerConfig.identify(stack), player.level())) {
                player.sendSystemMessage(Component.translatable("wayfarer.message.dimension_disabled"));
                return InteractionResult.FAIL;
            }
            if (WayfarerPotions.isDisabledLingering(stack)) {
                player.sendSystemMessage(Component.translatable("wayfarer.tooltip.lingering_disabled"));
                return InteractionResult.FAIL;
            }
            if (stack.is(Items.POTION)) {
                var potion = WayfarerPotions.fromStack(stack);
                if (WayfarerPotions.matches(potion, WayfarerPotions.RETURNING) && !Waypoints.has(player, Waypoint.LAST_DEATH)) {
                    player.sendSystemMessage(Component.translatable("wayfarer.message.no_death"));
                    return InteractionResult.FAIL;
                }
                if (WayfarerPotions.matches(potion, WayfarerPotions.HOME) && !Waypoints.has(player, Waypoint.LAST_BED)) {
                    player.sendSystemMessage(Component.translatable("wayfarer.message.no_bed"));
                    return InteractionResult.FAIL;
                }
            }
            return InteractionResult.PASS;
        });
    }
}
