package dev.ellireese.wayfarer.client;

import java.util.Map;
import java.util.Optional;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.FittingMultiLineTextWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.dialog.DialogConnectionAccess;
import net.minecraft.client.gui.screens.dialog.DialogScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.dialog.ActionButton;
import net.minecraft.server.dialog.MultiActionDialog;
import net.minecraft.server.dialog.body.PlainMessage;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Vector2i;

public final class FriendshipDialogScreen extends DialogScreen<MultiActionDialog> {
    private static final int MAX_BUTTON_WIDTH = 115;
    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_GAP = 5;
    private final MultiActionDialog request;
    private Button blockButton;
    private Component blockTooltip;
    private List<FormattedCharSequence> bodyLines = List.of();
    private int bodyY;

    public FriendshipDialogScreen(Screen previous, MultiActionDialog request, DialogConnectionAccess connection) {
        super(previous, request, connection);
        this.request = request;
    }

    public void initFriendship() {
        int buttonWidth = Math.min(MAX_BUTTON_WIDTH, Math.max(1, (width - 24 - 2 * BUTTON_GAP) / 3));
        int left = Math.round(width * 0.52f) - (3 * buttonWidth + 2 * BUTTON_GAP) / 2;
        var body = (PlainMessage) request.common().body().getFirst();
        int bodyWidth = Math.max(1, Math.min(width - 24, 280));
        bodyLines = font.split(body.contents(), bodyWidth);
        int bodyHeight = bodyLines.size() * font.lineHeight;
        int firstBodyY = Math.round(height * 0.353f + font.lineHeight * titleScale() / 2) + 5;
        bodyY = Math.max(firstBodyY, Math.round(height * 0.458f) - bodyHeight / 2);
        int lastButtonCenter = height - BUTTON_HEIGHT / 2 - 8;
        int preferredButtonCenter = Math.max(Math.round(height * 0.56f), Math.round(height * 0.46f) + 29);
        int buttonCenterY = Math.min(lastButtonCenter, Math.max(preferredButtonCenter,
                bodyY + bodyHeight + BUTTON_HEIGHT / 2 + 12));
        if (bodyY + bodyHeight + 12 > buttonCenterY - BUTTON_HEIGHT / 2) {
            bodyY = firstBodyY;
            int maxBodyHeight = Math.max(1, buttonCenterY - BUTTON_HEIGHT / 2 - 12 - bodyY);
            int bodyX = Math.round(width * 0.513f) - bodyWidth / 2;
            addRenderableWidget(new FittingMultiLineTextWidget(bodyX, bodyY, bodyWidth, maxBodyHeight, body.contents(), font));
            bodyLines = List.of();
        }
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
        float titleScale = titleScale();
        var pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(titleX, titleY - font.lineHeight * titleScale / 2);
        pose.scale(titleScale, titleScale);
        graphics.centeredText(font, getTitle(), 0, 0, 0xffffffff);
        pose.popMatrix();

        int lineY = bodyY;
        for (var line : bodyLines) {
            graphics.centeredText(font, line, Math.round(width * 0.513f), lineY, 0xffffffff);
            lineY += font.lineHeight;
        }

        if (blockTooltip != null && blockButton.isHoveredOrFocused()) {
            int above = blockButton.getY() - 6;
            graphics.setTooltipForNextFrame(font, font.split(blockTooltip, Math.max(1, width - 24)),
                    (screenWidth, screenHeight, x, y, tooltipWidth, tooltipHeight) ->
                            new Vector2i(Math.max(5, Math.min(blockButton.getX(), screenWidth - tooltipWidth - 6)),
                                    Math.max(5, above - tooltipHeight)), mouseX, mouseY, false);
        }
    }

    private float titleScale() {
        return Math.min(2.4f, Math.max(1, width - 24) / (float) Math.max(1, font.width(getTitle())));
    }

    @Override
    public void onClose() {
        request.exitAction().ifPresentOrElse(this::activate, () -> runAction(Optional.empty()));
    }

    private void activate(ActionButton action) {
        runAction(action.action().flatMap(value -> value.createAction(Map.of())));
    }
}
