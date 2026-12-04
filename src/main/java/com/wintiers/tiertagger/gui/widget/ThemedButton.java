package com.wintiers.tiertagger.gui.widget;

import com.wintiers.tiertagger.gui.theme.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

public class ThemedButton extends AbstractButton {
    public enum Variant {
        GOLD,
        DARK
    }

    private final Variant variant;
    private final Consumer<ThemedButton> action;

    public ThemedButton(int width, Component message, Variant variant, Consumer<ThemedButton> action) {
        this(0, 0, width, 20, message, variant, action);
    }

    public ThemedButton(int x, int y, int width, int height, Component message, Variant variant, Consumer<ThemedButton> action) {
        super(x, y, width, height, message);
        this.variant = variant;
        this.action = action;
    }

    @Override
    public void onPress(InputWithModifiers input) {
        action.accept(this);
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (!Theme.winTiers()) {
            extractDefaultSprite(graphics);
            extractDefaultLabel(graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
            return;
        }
        boolean gold = variant == Variant.GOLD;
        int face = gold ? Theme.GOLD : Theme.DARK;
        int edge = gold ? Theme.GOLD_EDGE : Theme.DARK_EDGE;
        int text = gold ? Theme.GOLD_TEXT : Theme.TEXT;
        if (!active) {
            face = Theme.PANEL_2;
            edge = Theme.DARK_EDGE;
            text = Theme.MUTED_2;
        } else if (isHoveredOrFocused()) {
            face = Theme.lighten(face, 0.12f);
        }
        Theme.depth(graphics, getX(), getY(), getWidth(), getHeight(), face, edge);
        Font font = Minecraft.getInstance().font;
        int textY = getY() + (getHeight() - 2 - font.lineHeight) / 2 + 1;
        graphics.text(font, getMessage(), getX() + (getWidth() - font.width(getMessage())) / 2, textY, text, false);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
