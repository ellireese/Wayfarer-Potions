package dev.ellireese.wayfarer;

import dev.ellireese.wayfarer.effect.TeleportCountdown;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BedBlock;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.PlayerSetSpawnEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

final class WayfarerEvents {
    private WayfarerEvents() {}

    static void register() {
        var bus = NeoForge.EVENT_BUS;
        bus.addListener(EventPriority.LOWEST, WayfarerEvents::onDeath);
        bus.addListener(EventPriority.LOWEST, WayfarerEvents::onSetSpawn);
        bus.addListener(WayfarerEvents::onRightClick);
        bus.addListener((RegisterCommandsEvent event) -> FriendshipRequests.registerCommands(event.getDispatcher()));
        bus.addListener((ServerTickEvent.Post event) -> {
            TeleportCountdown.tick(event.getServer());
            FriendshipRequests.tick(event.getServer());
        });
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                TeleportCountdown.disconnect(player);
                FriendshipRequests.disconnect(player);
            }
        });
    }

    private static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            Waypoints.record(player, Waypoint.LAST_DEATH);
            PlayerHeads.drop(player, event.getSource());
        }
    }

    private static void onSetSpawn(PlayerSetSpawnEvent event) {
        var position = event.getNewSpawn();
        if (event.getEntity() instanceof ServerPlayer player && !event.isForced()
                && position != null && player.level().dimension().equals(event.getSpawnLevel())
                && player.level().getBlockState(position).getBlock() instanceof BedBlock) {
            Waypoints.record(player, Waypoint.LAST_BED, position);
        }
    }

    private static void onRightClick(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        var stack = event.getItemStack();
        if (WayfarerConfig.isDisabled(stack)) {
            reject(event, player, "wayfarer.message.disabled");
            return;
        }
        if (WayfarerConfig.blockedIn(WayfarerConfig.identify(stack), player.level())) {
            reject(event, player, "wayfarer.message.dimension_disabled");
            return;
        }
        if (WayfarerPotions.isDisabledLingering(stack)) {
            reject(event, player, "wayfarer.tooltip.lingering_disabled");
        } else if (stack.is(Items.POTION)) {
            var potion = WayfarerPotions.fromStack(stack);
            if (WayfarerPotions.matches(potion, WayfarerPotions.RETURNING) && !Waypoints.has(player, Waypoint.LAST_DEATH)) {
                reject(event, player, "wayfarer.message.no_death");
            } else if (WayfarerPotions.matches(potion, WayfarerPotions.HOME) && !Waypoints.has(player, Waypoint.LAST_BED)) {
                reject(event, player, "wayfarer.message.no_bed");
            }
        }
    }

    private static void reject(PlayerInteractEvent.RightClickItem event, ServerPlayer player, String message) {
        player.sendSystemMessage(Component.translatable(message));
        event.setCancellationResult(InteractionResult.FAIL);
        event.setCanceled(true);
    }
}
