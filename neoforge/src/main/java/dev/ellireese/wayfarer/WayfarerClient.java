package dev.ellireese.wayfarer;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@Mod(value = Wayfarer.MOD_ID, dist = Dist.CLIENT)
public final class WayfarerClient {
    public WayfarerClient(IEventBus bus) {
        bus.addListener(WayfarerClient::addPack);
        bus.addListener(WayfarerClient::filterCreativeTab);
        NeoForge.EVENT_BUS.addListener(WayfarerClient::addTooltip);
    }

    private static void addPack(AddPackFindersEvent event) {
        event.addPackFinders(Wayfarer.id("resourcepacks/custom_potion_sprite"), PackType.CLIENT_RESOURCES,
                Component.literal("Custom Wayfarer Potion Sprite"), PackSource.BUILT_IN, false, Pack.Position.TOP);
    }

    private static void filterCreativeTab(BuildCreativeModeTabContentsEvent event) {
        event.removeIf(WayfarerPotions::isHiddenVariant, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
    }

    private static void addTooltip(ItemTooltipEvent event) {
        var stack = event.getItemStack();
        var potion = WayfarerPotions.fromStack(stack);
        if (!WayfarerPotions.isTravelPotion(potion)) {
            return;
        }
        String key;
        if (WayfarerPotions.isDisabledLingering(stack)) {
            key = "wayfarer.tooltip.lingering_disabled";
        } else if (WayfarerPotions.matches(potion, WayfarerPotions.WANDERLUST)) {
            key = "wayfarer.tooltip.wanderlust";
        } else {
            key = WayfarerPotions.matches(potion, WayfarerPotions.RETURNING)
                    ? "wayfarer.tooltip.returning" : "wayfarer.tooltip.home";
        }
        event.getToolTip().add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
    }
}
