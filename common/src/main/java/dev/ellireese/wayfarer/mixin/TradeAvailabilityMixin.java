package dev.ellireese.wayfarer.mixin;

import dev.ellireese.wayfarer.WayfarerConfig;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = VillagerTrade.class, remap = false)
abstract class TradeAvailabilityMixin {
    @Inject(method = "getOffer", at = @At("RETURN"), cancellable = true)
    private void wayfarerFilterDisabledTrade(LootContext context, CallbackInfoReturnable<MerchantOffer> result) {
        MerchantOffer offer = result.getReturnValue();
        if (offer != null && (WayfarerConfig.isDisabled(offer.getResult())
                || WayfarerConfig.blockClericTrade(context.getOptional(LootContextParams.THIS_ENTITY), offer.getResult()))) {
            result.setReturnValue(null);
        }
    }
}
