package dev.ellireese.wayfarer.mixin;

import dev.ellireese.wayfarer.WayfarerConfig;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ItemStack.class, remap = false)
abstract class ItemStackMixin {
    // NeoForge overrides the vanilla ItemInstance default method on ItemStack.
    @Inject(method = "getMaxStackSize", at = @At("RETURN"), cancellable = true, require = 0)
    private void wayfarerLimitNeoForgePotionStack(CallbackInfoReturnable<Integer> result) {
        if (!WayfarerConfig.potionStackingEnabled() && result.getReturnValueI() > 1
                && WayfarerConfig.isWayfarerPotion((ItemStack) (Object) this)) {
            result.setReturnValue(1);
        }
    }

    @Redirect(method = "validateStrict", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;getMaxStackSize()I"))
    private static int wayfarerValidateStoredCount(ItemStack stack) {
        // Old potion stacks must still serialize after the inventory limit changes.
        if (!WayfarerConfig.potionStackingEnabled() && stack.getCount() > 1 && WayfarerConfig.isWayfarerPotion(stack)) {
            return stack.getOrDefault(DataComponents.MAX_STACK_SIZE, 1);
        }
        return stack.getMaxStackSize();
    }
}
