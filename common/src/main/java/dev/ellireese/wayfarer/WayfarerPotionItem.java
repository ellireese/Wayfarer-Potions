package dev.ellireese.wayfarer;

import net.minecraft.core.Holder;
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
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.level.Level;

final class WayfarerPotionItem extends PotionItem {
    private final String name;

    private WayfarerPotionItem(Properties properties, String name) {
        super(properties);
        this.name = name;
    }

    static WayfarerPotionItem create(String name, Holder<Potion> potion) {
        var id = Wayfarer.id(name);
        var properties = new Properties().setId(ResourceKey.create(Registries.ITEM, id)).stacksTo(16)
                .component(DataComponents.POTION_CONTENTS, new PotionContents(potion))
                .component(DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK)
                .usingConvertsTo(Items.GLASS_BOTTLE);
        return new WayfarerPotionItem(properties, name);
    }

    @Override
    public ItemStack getDefaultInstance() {
        return new ItemStack(this);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.minecraft.potion.effect." + name);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer serverPlayer) {
            var stack = player.getItemInHand(hand);
            if (WayfarerConfig.isDisabled(stack)) {
                serverPlayer.sendSystemMessage(Component.translatable("wayfarer.message.disabled"));
                return InteractionResult.FAIL;
            }
            if (WayfarerConfig.blockedIn(WayfarerConfig.identify(stack), level)) {
                serverPlayer.sendSystemMessage(Component.translatable("wayfarer.message.dimension_disabled"));
                return InteractionResult.FAIL;
            }
            var potion = WayfarerPotions.fromStack(player.getItemInHand(hand));
            if (WayfarerPotions.matches(potion, WayfarerPotions.HOME) && !Waypoints.has(serverPlayer, Waypoint.LAST_BED)) {
                serverPlayer.sendSystemMessage(Component.translatable("wayfarer.message.no_bed"));
                return InteractionResult.FAIL;
            }
            if (WayfarerPotions.matches(potion, WayfarerPotions.RETURNING) && !Waypoints.has(serverPlayer, Waypoint.LAST_DEATH)) {
                serverPlayer.sendSystemMessage(Component.translatable("wayfarer.message.no_death"));
                return InteractionResult.FAIL;
            }
        }
        return super.use(level, player, hand);
    }
}
