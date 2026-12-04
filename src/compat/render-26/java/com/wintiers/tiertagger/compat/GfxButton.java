package com.wintiers.tiertagger.compat;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.network.chat.Component;

public abstract class GfxButton extends AbstractButton {
    protected GfxButton(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    @Override
    protected final void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        drawContents(new Gfx(graphics), mouseX, mouseY, partialTick);
    }

    protected abstract void drawContents(Gfx graphics, int mouseX, int mouseY, float partialTick);

    protected final void drawVanilla(Gfx graphics) {
        extractDefaultSprite(graphics.raw());
        extractDefaultLabel(graphics.raw().textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
    }
}
