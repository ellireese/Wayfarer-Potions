package dev.ellireese.wayfarer.mixin.client;

import dev.ellireese.wayfarer.client.FriendshipDialogScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.dialog.DialogConnectionAccess;
import net.minecraft.client.gui.screens.dialog.DialogScreen;
import net.minecraft.client.gui.screens.dialog.DialogScreens;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.server.dialog.MultiActionDialog;
import net.minecraft.server.dialog.body.PlainMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = DialogScreens.class, remap = false)
abstract class DialogScreensMixin {
    @Inject(method = "createFromData", at = @At("HEAD"), cancellable = true)
    private static void wayfarerCenterRequest(Dialog dialog, Screen previous, DialogConnectionAccess connection,
                                              CallbackInfoReturnable<DialogScreen<?>> callback) {
        if (dialog instanceof MultiActionDialog request && request.actions().size() == 3
                && request.common().title().getContents() instanceof TranslatableContents title
                && title.getKey().equals("wayfarer.friendship.title")
                && request.common().body().size() == 1 && request.common().body().getFirst() instanceof PlainMessage) {
            callback.setReturnValue(new FriendshipDialogScreen(previous, request, connection));
        }
    }
}
