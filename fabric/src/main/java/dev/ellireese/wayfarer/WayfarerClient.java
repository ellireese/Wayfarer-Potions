package dev.ellireese.wayfarer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public final class WayfarerClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        var container = FabricLoader.getInstance().getModContainer(Wayfarer.MOD_ID).orElseThrow();
        if (!ResourceLoader.registerBuiltinPack(Wayfarer.id("custom_potion_sprite"), container,
                Component.literal("Custom Wayfarer Potion Sprite"), PackActivationType.NORMAL)) {
            Wayfarer.LOGGER.warn("Could not register Custom Wayfarer Potion Sprite.");
        }

        CreativeModeTabEvents.MODIFY_OUTPUT_ALL.register((tab, output) -> {
            output.getDisplayStacks().removeIf(WayfarerPotions::isHiddenVariant);
            output.getSearchTabStacks().removeIf(WayfarerPotions::isHiddenVariant);
        });
        ItemTooltipCallback.EVENT.register((stack, context, flag, tooltip) -> {
            var potion = WayfarerPotions.fromStack(stack);
            if (!WayfarerPotions.isTravelPotion(potion)) {
                return;
            }
            String key;
            if (WayfarerPotions.isDisabledLingering(stack)) {
                key = "wayfarer.tooltip.lingering_disabled";
            } else if (potion == WayfarerPotions.WANDERLUST) {
                key = "wayfarer.tooltip.wanderlust";
            } else {
                key = potion == WayfarerPotions.RETURNING ? "wayfarer.tooltip.returning" : "wayfarer.tooltip.home";
            }
            tooltip.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
        });
    }
}
