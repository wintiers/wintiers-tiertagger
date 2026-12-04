package com.wintiers.tiertagger.compat;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.joml.Matrix3x2fStack;

public final class Gfx {
    private final GuiGraphics graphics;

    Gfx(GuiGraphics graphics) {
        this.graphics = graphics;
    }

    GuiGraphics raw() {
        return graphics;
    }

    public void fill(int x1, int y1, int x2, int y2, int color) {
        graphics.fill(x1, y1, x2, y2, color);
    }

    public void text(Font font, Component text, int x, int y, int color, boolean shadow) {
        graphics.drawString(font, text, x, y, color, shadow);
    }

    public Matrix3x2fStack pose() {
        return graphics.pose();
    }

    public void nextStratum() {
        graphics.nextStratum();
    }
}
