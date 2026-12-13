package dev.ellireese.wayfarer;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SplashPotionItem;
import net.minecraft.world.level.Level;

final class FriendshipSplashPotion extends SplashPotionItem {
    FriendshipSplashPotion() {
        super(new Properties().setId(ResourceKey.create(Registries.ITEM, Wayfarer.id("splash_friendship"))).stacksTo(16));
    }

    @Override
    public Component getName(ItemStack stack) {
        var target = FriendshipPotion.Target.from(stack);
        return target == null ? Component.translatable("wayfarer.friendship.splash_unlinked")
                : Component.translatable("wayfarer.friendship.splash_linked", target.name());
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return FriendshipPotion.Target.from(stack) != null;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            return FriendshipPotion.Target.from(player.getItemInHand(hand)) == null
                    ? InteractionResult.FAIL : InteractionResult.SUCCESS_SERVER;
        }
        var potion = WayfarerConfig.Potion.FRIENDSHIP;
        if (!WayfarerConfig.enabled(potion) || !WayfarerConfig.get(potion).specialSplash()
                || WayfarerConfig.blockedIn(potion, level)) {
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.sendSystemMessage(Component.translatable("wayfarer.friendship.unavailable"));
            }
            return InteractionResult.FAIL;
        }
        if (FriendshipPotion.Target.from(player.getItemInHand(hand)) == null) {
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.sendSystemMessage(Component.translatable("wayfarer.friendship.needs_head"));
            }
            return InteractionResult.FAIL;
        }
        return super.use(level, player, hand);
    }
}
