package dev.ellireese.wayfarer;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

public final class Waypoints {
    private static final int MAX_RISE = 8;

    private Waypoints() {
    }

    public static void record(ServerPlayer player, Waypoint waypoint) {
        WayfarerAttachments.set(player, waypoint, GlobalPos.of(player.level().dimension(), player.blockPosition()));
    }

    public static void record(ServerPlayer player, Waypoint waypoint, BlockPos position) {
        WayfarerAttachments.set(player, waypoint, GlobalPos.of(player.level().dimension(), position));
    }

    public static boolean has(ServerPlayer player, Waypoint waypoint) {
        return WayfarerAttachments.get(player, waypoint) != null;
    }

    public static void warpTo(ServerLevel level, LivingEntity entity, Waypoint waypoint, String missingMessageKey) {
        if (entity instanceof ServerPlayer player) {
            GlobalPos position = WayfarerAttachments.get(player, waypoint);
            if (position == null) {
                player.sendSystemMessage(Component.translatable(missingMessageKey));
            } else {
                MinecraftServer server = level.getServer();
                if (server != null) {
                    ServerLevel destinationLevel = server.getLevel(position.dimension());
                    if (destinationLevel == null) {
                        player.sendSystemMessage(Component.translatable("wayfarer.message.dimension_missing"));
                    } else {
                        BlockPos origin = player.blockPosition();
                        ServerLevel originLevel = player.level();
                        server.schedule(server.wrapRunnable(() -> {
                            if (!player.isRemoved()) {
                                originLevel.playSound(null, origin, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
                                Vec3 destination = landingSpot(destinationLevel, position.pos());
                                player.teleport(new TeleportTransition(destinationLevel, destination, Vec3.ZERO, player.getYRot(), player.getXRot(), TeleportTransition.DO_NOTHING));
                                destinationLevel.playSound(null, BlockPos.containing(destination), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
                            }
                        }));
                    }
                }
            }
        }
    }

    private static Vec3 landingSpot(ServerLevel level, BlockPos origin) {
        for (int rise = 0; rise <= MAX_RISE; rise++) {
            BlockPos candidate = origin.above(rise);
            if (level.getBlockState(candidate).isAir() && level.getBlockState(candidate.above()).isAir()) {
                return new Vec3(candidate.getX() + 0.5, candidate.getY(), candidate.getZ() + 0.5);
            }
        }

        return new Vec3(origin.getX() + 0.5, origin.getY() + 1.0, origin.getZ() + 0.5);
    }
}
