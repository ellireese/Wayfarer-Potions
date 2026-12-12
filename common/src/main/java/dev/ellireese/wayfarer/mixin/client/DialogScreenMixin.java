package dev.ellireese.wayfarer.mixin.client;

import dev.ellireese.wayfarer.client.FriendshipDialogScreen;
import net.minecraft.client.gui.screens.dialog.DialogScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DialogScreen.class, remap = false)
abstract class DialogScreenMixin {
    @Inject(method = "init", at = @At("HEAD"), cancellable = true)
    private void wayfarerInitRequest(CallbackInfo callback) {
        if ((Object) this instanceof FriendshipDialogScreen screen) {
            screen.initFriendship();
            callback.cancel();
        }
    }
}
