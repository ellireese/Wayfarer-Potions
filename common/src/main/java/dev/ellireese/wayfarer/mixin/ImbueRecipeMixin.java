package dev.ellireese.wayfarer.mixin;

import dev.ellireese.wayfarer.WayfarerPotions;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.ImbueRecipe;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ImbueRecipe.class, remap = false)
abstract class ImbueRecipeMixin {
    @Inject(method = "matches(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/world/level/Level;)Z",
            at = @At("RETURN"), cancellable = true)
    private void wayfarerRejectLingering(CraftingInput input, Level level, CallbackInfoReturnable<Boolean> result) {
        if (result.getReturnValueZ() && input.items().stream().anyMatch(WayfarerPotions::isDisabledLingering)) {
            result.setReturnValue(false);
        }
    }
}
