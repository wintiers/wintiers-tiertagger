package com.wintiers.tiertagger.compat;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public abstract class GfxScreen extends Screen {
    protected GfxScreen(Component title) {
        super(title);
    }

    @Override
    public final void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        draw(new Gfx(graphics), mouseX, mouseY, partialTick);
    }

    protected void draw(Gfx graphics, int mouseX, int mouseY, float partialTick) {
        drawWidgets(graphics, mouseX, mouseY, partialTick);
    }

    protected final void drawWidgets(Gfx graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics.raw(), mouseX, mouseY, partialTick);
    }
}
