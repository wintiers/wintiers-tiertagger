package com.wintiers.tiertagger.gui.theme;

import com.wintiers.tiertagger.WinTiersTagger;
import com.wintiers.tiertagger.config.TaggerConfig;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public final class Theme {
    public static final int BACKGROUND = 0xFF0A0B0E;
    public static final int PANEL = 0xFF121318;
    public static final int PANEL_2 = 0xFF18191E;
    public static final int PANEL_3 = 0xFF202127;
    public static final int BORDER = 0xFF26272E;
    public static final int TEXT = 0xFFFFFFFF;
    public static final int SOFT = 0xFFC4C6CF;
    public static final int MUTED = 0xFF9A9CA8;
    public static final int MUTED_2 = 0xFF7C7E8B;
    public static final int GOLD = 0xFFFDC71B;
    public static final int GOLD_EDGE = 0xFFD0850F;
    public static final int GOLD_TEXT = 0xFF17130A;
    public static final int DARK = 0xFF202127;
    public static final int DARK_EDGE = 0xFF16171C;
    public static final int ROW = 0x0AFFFFFF;
    public static final int ROW_HOVER = 0x14FFFFFF;
    public static final int DIVIDER = 0x16FFFFFF;

    private static final String[] SMALL_CROWN = {
            "....L....",
            "...LGL...",
            "L..GGG..L",
            "GL.GGG.LG",
            "GGLGGGLGG",
            "MGGGGGGGM",
            ".DDDDDDD.",
    };

    private Theme() {
    }

    public static GuiStyle style() {
        TaggerConfig config = WinTiersTagger.config();
        return config == null ? GuiStyle.WINTIERS : config.guiStyle();
    }

    public static boolean winTiers() {
        return style() == GuiStyle.WINTIERS;
    }

    public static void rounded(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int color) {
        if (width < 3 || height < 3) {
            graphics.fill(x, y, x + width, y + height, color);
            return;
        }
        graphics.fill(x + 1, y, x + width - 1, y + height, color);
        graphics.fill(x, y + 1, x + 1, y + height - 1, color);
        graphics.fill(x + width - 1, y + 1, x + width, y + height - 1, color);
    }

    public static void depth(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int face, int edge) {
        rounded(graphics, x, y, width, height, edge);
        rounded(graphics, x, y, width, height - 2, face);
    }

    public static void fadingLine(GuiGraphicsExtractor graphics, int x, int y, int width) {
        int steps = 12;
        for (int i = 0; i < steps; i++) {
            int alpha = 0x30 * (steps - i) / steps;
            int from = x + width * i / steps;
            int to = x + width * (i + 1) / steps;
            graphics.fill(from, y, to, y + 1, (alpha << 24) | 0xFFFFFF);
        }
    }

    private static void pixels(GuiGraphicsExtractor graphics, String[] art, int x, int y) {
        for (int row = 0; row < art.length; row++) {
            String line = art[row];
            for (int col = 0; col < line.length(); col++) {
                int color = switch (line.charAt(col)) {
                    case 'L' -> 0xFFFFF096;
                    case 'G' -> GOLD;
                    case 'M' -> 0xFFE8A012;
                    case 'D' -> 0xFFB0680A;
                    default -> 0;
                };
                if (color != 0) {
                    graphics.fill(x + col, y + row, x + col + 1, y + row + 1, color);
                }
            }
        }
    }

    public static Component wordmark() {
        return Component.empty()
                .append(Component.literal("win").withStyle(style -> style.withBold(true).withColor(TEXT)))
                .append(Component.literal("tiers").withStyle(style -> style.withBold(true).withItalic(true).withColor(GOLD)));
    }

    public static void header(GuiGraphicsExtractor graphics, Font font, int x, int y, Component subtitle) {
        pixels(graphics, SMALL_CROWN, x, y);
        int textX = x + SMALL_CROWN[0].length() + 4;
        graphics.text(font, wordmark(), textX, y, TEXT, false);
        int separatorX = textX + font.width(wordmark()) + 5;
        graphics.fill(separatorX, y, separatorX + 1, y + 7, BORDER);
        graphics.text(font, subtitle, separatorX + 6, y, MUTED, false);
    }

    public static void chevron(GuiGraphicsExtractor graphics, int x, int y, int color) {
        graphics.fill(x, y, x + 5, y + 1, color);
        graphics.fill(x + 1, y + 1, x + 4, y + 2, color);
        graphics.fill(x + 2, y + 2, x + 3, y + 3, color);
    }

    public static void check(GuiGraphicsExtractor graphics, int x, int y, int color) {
        graphics.fill(x, y + 3, x + 1, y + 4, color);
        graphics.fill(x + 1, y + 4, x + 2, y + 5, color);
        graphics.fill(x + 2, y + 5, x + 3, y + 6, color);
        graphics.fill(x + 3, y + 4, x + 4, y + 5, color);
        graphics.fill(x + 4, y + 3, x + 5, y + 4, color);
        graphics.fill(x + 5, y + 2, x + 6, y + 3, color);
        graphics.fill(x + 6, y + 1, x + 7, y + 2, color);
    }

    public static void scaledText(GuiGraphicsExtractor graphics, Font font, Component text, int x, int y, float scale, int color) {
        scaledText(graphics, font, text, x, y, scale, color, false);
    }

    public static void scaledText(GuiGraphicsExtractor graphics, Font font, Component text, int x, int y, float scale, int color, boolean shadow) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);
        graphics.text(font, text, 0, 0, color, shadow);
        graphics.pose().popMatrix();
    }

    public static int withAlpha(int rgb, int alpha) {
        return (alpha << 24) | (rgb & 0xFFFFFF);
    }

    public static int lighten(int argb, float amount) {
        int a = argb >>> 24;
        int r = Math.min(255, Math.round(((argb >> 16) & 0xFF) * (1 + amount)));
        int g = Math.min(255, Math.round(((argb >> 8) & 0xFF) * (1 + amount)));
        int b = Math.min(255, Math.round((argb & 0xFF) * (1 + amount)));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
