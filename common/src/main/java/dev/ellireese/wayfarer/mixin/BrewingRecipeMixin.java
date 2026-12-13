package dev.ellireese.wayfarer.mixin;

import dev.ellireese.wayfarer.Wayfarer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.BrewingInput;
import net.minecraft.world.item.crafting.BrewingRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BrewingRecipe.class, remap = false)
abstract class BrewingRecipeMixin {
    @Inject(method = "assemble(Lnet/minecraft/world/item/crafting/BrewingInput;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("RETURN"))
    private void wayfarerKeepFriendshipLink(BrewingInput input, CallbackInfoReturnable<ItemStack> callback) {
        var output = callback.getReturnValue();
        if (BuiltInRegistries.ITEM.getKey(output.getItem()).equals(Wayfarer.id("splash_friendship"))
                && BuiltInRegistries.ITEM.getKey(input.input().getItem()).equals(Wayfarer.id("friendship"))) {
            var link = input.input().get(DataComponents.CUSTOM_DATA);
            if (link != null) {
                output.set(DataComponents.CUSTOM_DATA, link);
            }
        }
    }
}
