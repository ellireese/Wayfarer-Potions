package dev.ellireese.wayfarer.mixin;

import dev.ellireese.wayfarer.WayfarerConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.MerchantContainer;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = MerchantContainer.class, remap = false)
abstract class ClericOfferMixin {
    @Shadow @Final private Merchant merchant;

    @Redirect(method = "updateSellItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/trading/MerchantOffer;isOutOfStock()Z"), require = 2)
    private boolean wayfarerCheckSavedOffer(MerchantOffer offer) {
        return offer.isOutOfStock() || (merchant instanceof Entity entity
                && WayfarerConfig.blockClericTrade(entity, offer.getResult()));
    }
}
