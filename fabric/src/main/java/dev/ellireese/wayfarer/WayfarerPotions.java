package dev.ellireese.wayfarer;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;

public final class WayfarerPotions {
    public static final Holder<Potion> RETURNING = register("returning", WayfarerEffects.RETURNING);
    public static final Holder<Potion> HOME = register("home", WayfarerEffects.HOME);
    public static final Holder<Potion> WANDERLUST = register("wanderlust", WayfarerEffects.WANDERLUST);

    private WayfarerPotions() {}

    private static Holder<Potion> register(String name, Holder<MobEffect> effect) {
        return Registry.registerForHolder(BuiltInRegistries.POTION, Wayfarer.id(name),
                new Potion(name, new MobEffectInstance(effect, 2)));
    }

    public static Holder<Potion> fromStack(ItemStack stack) {
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        return contents == null ? null : contents.potion().orElse(null);
    }

    public static boolean matches(Holder<Potion> potion, Holder<Potion> expected) {
        return potion != null && expected.unwrapKey().map(potion::is).orElse(false);
    }

    public static boolean isTravelPotion(Holder<Potion> potion) {
        return matches(potion, RETURNING) || matches(potion, HOME) || matches(potion, WANDERLUST);
    }

    public static boolean isDisabledLingering(ItemStack stack) {
        return stack.is(Items.LINGERING_POTION) && isTravelPotion(fromStack(stack));
    }

    public static boolean isHiddenVariant(ItemStack stack) {
        return isDisabledLingering(stack) || (stack.is(Items.TIPPED_ARROW) && isTravelPotion(fromStack(stack)));
    }

    public static void init() {
        Registry.register(BuiltInRegistries.ITEM, Wayfarer.id("home"), WayfarerPotionItem.create("home", HOME));
        Registry.register(BuiltInRegistries.ITEM, Wayfarer.id("returning"), WayfarerPotionItem.create("returning", RETURNING));
        Registry.register(BuiltInRegistries.ITEM, Wayfarer.id("wanderlust"), WayfarerPotionItem.create("wanderlust", WANDERLUST));
    }
}
