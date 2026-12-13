package dev.ellireese.wayfarer;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import java.util.UUID;

final class FriendshipPotion extends PotionItem {
    FriendshipPotion() {
        super(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Wayfarer.id("friendship"))).stacksTo(16));
    }

    record Target(String name, UUID uuid) {
        static Target from(ItemStack stack) {
            var data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            String name = data.getStringOr("wayfarer_friend_name", "");
            if (name.isEmpty()) {
                return null;
            }
            String uuid = data.getStringOr("wayfarer_friend_uuid", "");
            try {
                return new Target(name, uuid.isEmpty() ? null : UUID.fromString(uuid));
            } catch (IllegalArgumentException ignored) {
                return null;
            }
        }
    }

    @Override
    public Component getName(ItemStack stack) {
        var target = Target.from(stack);
        return target == null ? Component.translatable("wayfarer.friendship.unlinked")
                : Component.translatable("wayfarer.friendship.linked", target.name());
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return Target.from(stack) != null;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer serverPlayer) {
            FriendshipRequests.start(serverPlayer, hand);
        }
        return InteractionResult.SUCCESS;
    }

    static void consume(ServerPlayer player, InteractionHand hand) {
        if (player.hasInfiniteMaterials()) {
            return;
        }
        var held = player.getItemInHand(hand);
        held.shrink(1);
        var bottle = new ItemStack(Items.GLASS_BOTTLE);
        if (held.isEmpty()) {
            player.setItemInHand(hand, bottle);
        } else if (!player.getInventory().add(bottle)) {
            player.spawnAtLocation(player.level(), bottle);
        }
    }
}
