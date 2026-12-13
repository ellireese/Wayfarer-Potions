package dev.ellireese.wayfarer.mixin;

import dev.ellireese.wayfarer.SplashTravel;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ThrownSplashPotion.class, remap = false)
abstract class ThrownSplashPotionMixin {
    @Inject(method = "onHitAsPotion", at = @At("HEAD"), cancellable = true)
    private void wayfarerGroupSplash(ServerLevel level, ItemStack stack, HitResult hit, CallbackInfo callback) {
        if (SplashTravel.apply((ThrownSplashPotion) (Object) this, level, stack, hit)) {
            callback.cancel();
        }
    }
}
