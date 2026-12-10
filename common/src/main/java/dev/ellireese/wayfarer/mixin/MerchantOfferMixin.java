package dev.ellireese.wayfarer.mixin;

import dev.ellireese.wayfarer.WayfarerConfig;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = MerchantOffer.class, remap = false)
abstract class MerchantOfferMixin {
    @Inject(method = "isOutOfStock", at = @At("HEAD"), cancellable = true)
    private void wayfarerDisableSavedOffer(CallbackInfoReturnable<Boolean> result) {
        if (WayfarerConfig.isDisabled(((MerchantOffer)(Object)this).getResult())) {
            result.setReturnValue(true);
        }
    }
}
