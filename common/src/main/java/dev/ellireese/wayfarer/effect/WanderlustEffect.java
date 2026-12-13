package dev.ellireese.wayfarer.effect;

import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import dev.ellireese.wayfarer.WayfarerAttachments;
import dev.ellireese.wayfarer.WayfarerConfig;
import java.util.Set;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;

public final class WanderlustEffect extends MobEffect {
    private static final Identifier RTP_TAG = Identifier.fromNamespaceAndPath("ftbessentials", "ignore_rtp");
    private static final TagKey<Block> BLOCKS = TagKey.create(Registries.BLOCK, RTP_TAG);
    private static final TagKey<Biome> BIOMES = TagKey.create(Registries.BIOME, RTP_TAG);

    public WanderlustEffect() {
        super(MobEffectCategory.BENEFICIAL, 13002239);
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
        if (entity instanceof ServerPlayer player && canTravel(level, player)) {
            TeleportCountdown.start(player, "wayfarer.countdown.wanderlust", target -> teleport(target.level(), target));
        }

        return false;
    }

    @Override
    public void applyInstantaneousEffect(ServerLevel level, Entity source, Entity indirectSource, LivingEntity target, int amplifier, double strength) {
        this.applyEffectTick(level, target, amplifier);
    }

    private static void teleport(ServerLevel level, ServerPlayer player) {
        if (canTravel(level, player)) {
            if (!WayfarerAttachments.hasFtbEssentials()) {
                long now = System.currentTimeMillis();
                WayfarerAttachments.setNextUse(player, now + 600000L);
                message(player, "looking");
                if (findDestination(level, destination -> land(level, player, destination)) == null) {
                    message(player, "failed");
                }
            } else {
                Commands commands = level.getServer().getCommands();
                RootCommandNode root = commands.getDispatcher().getRoot();
                CommandNode ftbNamespace = root.getChild("ftbessentials");
                if (ftbNamespace != null && ftbNamespace.getChild("rtp") != null) {
                    commands.performPrefixedCommand(player.createCommandSourceStack(), "ftbessentials rtp");
                } else if (root.getChild("rtp") != null) {
                    commands.performPrefixedCommand(player.createCommandSourceStack(), "rtp");
                } else {
                    message(player, "disabled");
                }
            }
        }
    }

    private static boolean canTravel(ServerLevel level, ServerPlayer player) {
        return canTravel(level, player, WayfarerAttachments.hasFtbEssentials());
    }

    private static boolean canTravel(ServerLevel level, ServerPlayer player, boolean externalRtp) {
        if (!WayfarerConfig.enabled(WayfarerConfig.Potion.WANDERLUST)) {
            return false;
        }
        if (WayfarerConfig.blockedIn(WayfarerConfig.Potion.WANDERLUST, level)) {
            player.sendSystemMessage(Component.translatable("wayfarer.message.dimension_disabled"));
            return false;
        }
        if (externalRtp) {
            return true;
        } else if (level.dimension().equals(Level.END)) {
            message(player, "not_here");
            return false;
        } else {
            long now = System.currentTimeMillis();
            Long deadline = WayfarerAttachments.getNextUse(player);
            if (deadline != null && now < deadline) {
                player.sendSystemMessage(Component.translatable("wayfarer.wanderlust.cooldown", new Object[]{(deadline - now + 999L) / 1000L}));
                return false;
            } else {
                return true;
            }
        }
    }

    public static void splashTogether(ServerLevel level, List<ServerPlayer> players) {
        var trip = new SharedTrip(level);
        for (var player : players) {
            if (canTravel(level, player, false)) {
                TeleportCountdown.start(player, "wayfarer.countdown.wanderlust", trip::teleport);
            }
        }
    }

    private static final class SharedTrip {
        private final ServerLevel level;
        private boolean searched;
        private Vec3 destination;

        private SharedTrip(ServerLevel level) {
            this.level = level;
        }

        private void teleport(ServerPlayer player) {
            if (player.level() != level || !canTravel(level, player, false)) {
                return;
            }
            WayfarerAttachments.setNextUse(player, System.currentTimeMillis() + 600000L);
            message(player, "looking");
            if (!searched) {
                destination = findDestination(level, position -> true);
                searched = true;
            }
            if (destination == null || !land(level, player, destination)) {
                message(player, "failed");
            }
        }
    }

    private static boolean land(ServerLevel level, ServerPlayer player, Vec3 destination) {
        if (!player.teleportTo(level, destination.x, destination.y, destination.z, Set.of(), player.getYRot(), player.getXRot(), true)) {
            return false;
        }
        player.resetFallDistance();
        return true;
    }

    private static Vec3 findDestination(ServerLevel level, Predicate<Vec3> accept) {
        RandomSource random = level.getRandom();
        for (int attempt = 0; attempt < 100; attempt++) {
            double distance = 500.0 + random.nextDouble() * 24500.0;
            double angle = random.nextDouble() * 2.0 * Math.PI;
            var candidate = new BlockPos(Mth.floor(Math.cos(angle) * distance), 256, Mth.floor(Math.sin(angle) * distance));
            if (level.getWorldBorder().isWithinBounds(candidate) && !level.getBiome(candidate).is(BIOMES)) {
                var landing = findLanding(level, candidate);
                if (landing != null) {
                    var destination = Vec3.atBottomCenterOf(landing);
                    if (accept.test(destination)) {
                        return destination;
                    }
                }
            }
        }
        return null;
    }

    private static BlockPos findLanding(ServerLevel level, BlockPos candidate) {
        level.getChunkAt(candidate);
        BlockPos surface = level.getHeightmapPos(Types.MOTION_BLOCKING_NO_LEAVES, candidate);
        if (surface.getY() <= 0) {
            return null;
        } else if (surface.getY() < level.getLogicalHeight()) {
            return isSafe(level, surface.below()) ? surface : null;
        } else {
            for (BlockPos floor : BlockPos.spiralAround(candidate.atY(level.getSeaLevel()), 16, Direction.EAST, Direction.SOUTH)) {
                if (isSafe(level, floor) && level.isEmptyBlock(floor.above(3))) {
                    return floor.above();
                }
            }

            return null;
        }
    }

    private static boolean isSafe(ServerLevel level, BlockPos floor) {
        BlockState state = level.getBlockState(floor);
        return level.getWorldBorder().isWithinBounds(floor)
            && state.isFaceSturdy(level, floor, Direction.UP)
            && !state.is(BLOCKS)
            && state.getFluidState().isEmpty()
            && level.isEmptyBlock(floor.above())
            && level.isEmptyBlock(floor.above(2));
    }

    private static void message(ServerPlayer player, String key) {
        player.sendSystemMessage(Component.translatable("wayfarer.wanderlust." + key));
    }
}
