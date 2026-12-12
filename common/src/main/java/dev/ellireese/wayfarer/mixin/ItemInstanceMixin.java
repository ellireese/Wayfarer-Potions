package dev.ellireese.wayfarer.mixin;

import dev.ellireese.wayfarer.WayfarerConfig;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ItemInstance.class, remap = false)
interface ItemInstanceMixin {
    @Inject(method = "getMaxStackSize", at = @At("RETURN"), cancellable = true)
    private void wayfarerLimitPotionStack(CallbackInfoReturnable<Integer> result) {
        if (WayfarerConfig.potionStackingEnabled() || result.getReturnValueI() <= 1
                || !((Object) this instanceof ItemStack stack)) {
            return;
        }
        if (WayfarerConfig.isWayfarerPotion(stack)) {
            result.setReturnValue(1);
        }
    }
}
