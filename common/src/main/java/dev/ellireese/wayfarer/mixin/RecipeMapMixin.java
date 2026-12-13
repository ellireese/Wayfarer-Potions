package dev.ellireese.wayfarer.mixin;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMultimap;
import dev.ellireese.wayfarer.WayfarerConfig;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.predicates.PotionsPredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.BrewingRecipe;
import net.minecraft.world.item.crafting.PotionIngredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RecipeMap.class, remap = false)
abstract class RecipeMapMixin {
    @Inject(method = "lambda$create$0", at = @At("HEAD"), cancellable = true)
    private static void wayfarerConfigureBrewing(
            ImmutableMultimap.Builder<RecipeType<?>, RecipeHolder<?>> byType,
            ImmutableMap.Builder<ResourceKey<Recipe<?>>, RecipeHolder<?>> byKey,
            Holder.Reference<Recipe<?>> entry, CallbackInfo callback) {
        if (!(entry.value() instanceof BrewingRecipe brewing)) {
            return;
        }
        var output = brewing.getOutput();
        var potion = WayfarerConfig.identify(BuiltInRegistries.ITEM.getKey(output.item().value()),
                output.components().get(DataComponentMap.EMPTY, DataComponents.POTION_CONTENTS));
        if (potion == null) {
            return;
        }
        var config = WayfarerConfig.get(potion);
        if (!config.enabled() || (!config.specialSplash()
                && entry.key().identifier().equals(dev.ellireese.wayfarer.Wayfarer.id("brewing/splash_friendship_gunpowder")))) {
            callback.cancel();
            return;
        }
        var key = entry.key().identifier();
        String recipeSuffix = "_awkward_" + potion.defaultReagent;
        if (!key.getNamespace().equals("wayfarer") || !config.customRecipe(potion)
                || !(key.getPath().equals("brewing/potion" + recipeSuffix)
                     || key.getPath().equals("brewing/splash_potion" + recipeSuffix))) {
            return;
        }
        var base = BuiltInRegistries.POTION.get(config.basePotion());
        var reagent = BuiltInRegistries.ITEM.get(config.reagent());
        if (base.isEmpty() || reagent.isEmpty() || reagent.get().value() == Items.AIR) {
            LoggerFactory.getLogger("wayfarer").warn(
                    "Unknown base potion or reagent for {} ({} + {}). Using the default recipe.",
                    potion.id, config.basePotion(), config.reagent());
            return;
        }
        var inputItem = key.getPath().startsWith("brewing/splash_") ? Items.SPLASH_POTION : Items.POTION;
        var recipe = new BrewingRecipe(PotionIngredient.of(inputItem, PotionsPredicate.ofPotion(base.get())),
                PotionIngredient.of(reagent.get().value()), output);
        var replacement = new RecipeHolder<>(entry.key(), recipe);
        byType.put(recipe.getType(), replacement);
        byKey.put(entry.key(), replacement);
        callback.cancel();
    }
}
