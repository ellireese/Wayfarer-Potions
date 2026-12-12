package dev.ellireese.wayfarer.client;

import java.util.Map;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.dialog.DialogConnectionAccess;
import net.minecraft.client.gui.screens.dialog.DialogScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.dialog.ActionButton;
import net.minecraft.server.dialog.MultiActionDialog;
import net.minecraft.server.dialog.body.PlainMessage;
import org.joml.Vector2i;

public final class FriendshipDialogScreen extends DialogScreen<MultiActionDialog> {
    private static final int MAX_BUTTON_WIDTH = 115;
    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_GAP = 5;
    private final MultiActionDialog request;
    private Button blockButton;
    private Component blockTooltip;
    private int buttonCenterY;

    public FriendshipDialogScreen(Screen previous, MultiActionDialog request, DialogConnectionAccess connection) {
        super(previous, request, connection);
        this.request = request;
    }

    public void initFriendship() {
        int buttonWidth = Math.min(MAX_BUTTON_WIDTH, Math.max(1, (width - 24 - 2 * BUTTON_GAP) / 3));
        int left = Math.round(width * 0.52f) - (3 * buttonWidth + 2 * BUTTON_GAP) / 2;
        buttonCenterY = Math.max(Math.round(height * 0.56f), Math.round(height * 0.46f) + 29);
        for (int index = 0; index < request.actions().size(); index++) {
            var action = request.actions().get(index);
            var button = addRenderableWidget(Button.builder(action.button().label(), ignored -> activate(action))
                    .bounds(left + index * (buttonWidth + BUTTON_GAP), buttonCenterY - BUTTON_HEIGHT / 2,
                            buttonWidth, BUTTON_HEIGHT).build());
            if (index == 2) {
                blockButton = button;
                blockTooltip = action.button().tooltip().orElse(null);
            }
        }
    }

    @Override
    protected void repositionElements() {
        rebuildWidgets();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        int titleX = Math.round(width * 0.516f);
        int titleY = Math.round(height * 0.353f);
        float titleScale = Math.min(2.4f, (width - 24f) / Math.max(1, font.width(getTitle())));
        var pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(titleX, titleY - font.lineHeight * titleScale / 2);
        pose.scale(titleScale, titleScale);
        graphics.centeredText(font, getTitle(), 0, 0, 0xffffffff);
        pose.popMatrix();

        var body = (PlainMessage) request.common().body().getFirst();
        var lines = font.split(body.contents(), Math.min(width - 24, 280));
        int bodyY = Math.round(height * 0.458f) - lines.size() * font.lineHeight / 2;
        for (var line : lines) {
            graphics.centeredText(font, line, Math.round(width * 0.513f), bodyY, 0xffffffff);
            bodyY += font.lineHeight;
        }

        if (blockTooltip != null && blockButton.isHoveredOrFocused()) {
            int above = blockButton.getY() - 6;
            graphics.setTooltipForNextFrame(font, font.split(blockTooltip, Math.max(1, width - 24)),
                    (screenWidth, screenHeight, x, y, tooltipWidth, tooltipHeight) ->
                            new Vector2i(Math.max(5, Math.min(blockButton.getX(), screenWidth - tooltipWidth - 6)),
                                    Math.max(5, above - tooltipHeight)), mouseX, mouseY, false);
        }
    }

    @Override
    public void onClose() {
        request.exitAction().ifPresentOrElse(this::activate, () -> runAction(Optional.empty()));
    }

    private void activate(ActionButton action) {
        runAction(action.action().flatMap(value -> value.createAction(Map.of())));
    }
}
