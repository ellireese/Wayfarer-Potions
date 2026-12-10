package dev.ellireese.wayfarer.effect;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.MinecraftServer;

public final class TeleportCountdown {
    private static final Map<ServerPlayer, Pending> pendingByPlayer = new HashMap<>();

    private TeleportCountdown() {
    }

    static void start(ServerPlayer player, String messageKey, Consumer<ServerPlayer> teleport) {
        int startTick = player.level().getServer().getTickCount();
        if (pendingByPlayer.putIfAbsent(player, new Pending(startTick, messageKey, teleport)) == null) {
            announce(player, messageKey, 3);
            particles(player);
        }
    }

    private static void announce(ServerPlayer player, String messageKey, int seconds) {
        player.sendOverlayMessage(Component.translatable(messageKey, seconds));
    }

    private static void particles(ServerPlayer player) {
        player.level().sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 0.9, player.getZ(), 12, 0.45, 0.7, 0.45, 0.07);
    }

    public static void disconnect(ServerPlayer player) {
        pendingByPlayer.remove(player);
    }

    public static void tick(MinecraftServer server) {
        var iterator = pendingByPlayer.entrySet().iterator();

        while (iterator.hasNext()) {
            var entry = iterator.next();
            ServerPlayer player = entry.getKey();
            if (player.level().getServer() == server) {
                Pending pending = entry.getValue();
                int elapsedTicks = server.getTickCount() - pending.startTick();
                if (!player.isAlive() || player.isRemoved()) {
                    iterator.remove();
                } else if (elapsedTicks >= 60) {
                    iterator.remove();
                    player.sendOverlayMessage(Component.empty());
                    pending.teleport().accept(player);
                } else if (elapsedTicks > 0) {
                    if (elapsedTicks % 20 == 0) {
                        announce(player, pending.messageKey(), 3 - elapsedTicks / 20);
                    }

                    if (elapsedTicks % 4 == 0) {
                        particles(player);
                    }
                }
            }
        }
    }

    private record Pending(int startTick, String messageKey, Consumer<ServerPlayer> teleport) {
    }
}
