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
    private static final String[] OAK = {".###.", "#####", "#####", "#####", "..|..", "..|..", "..|.."};
    private static final String[] SPRUCE = {"..#..", ".###.", "..#..", ".###.", "#####", ".###.", "#####", "..|..", "..|.."};
    private static final int[] TREE_COLUMNS = {3, 11, 19, 58, 66, 74, 83};
    private static final int BLOCK = 8;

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

    public static void background(GuiGraphicsExtractor graphics, int width, int height, int glow) {
        graphics.fill(0, 0, width, height, BACKGROUND);
        scenery(graphics, width, height);
        graphics.fillGradient(0, 0, width, Math.min(height, 140), (0x22 << 24) | (glow & 0xFFFFFF), glow & 0xFFFFFF);
    }

    private static void scenery(GuiGraphicsExtractor graphics, int width, int height) {
        int columns = width / BLOCK + 1;
        int[] ground = new int[Math.max(columns, 96)];
        for (int x = 0; x < ground.length; x++) {
            int h = 3 + (int) Math.round(1.2 * Math.sin(x * 0.35) + 0.8 * Math.sin(x * 0.11 + 1.3));
            ground[x] = Math.max(2, Math.min(5, h));
        }
        for (int x = 0; x < columns; x++) {
            for (int y = 0; y < ground[x]; y++) {
                block(graphics, x, y, height, y == ground[x] - 1 ? 1f : 0.7f);
            }
        }
        for (int t = 0; t < TREE_COLUMNS.length; t++) {
            String[] tree = t % 2 == 0 ? OAK : SPRUCE;
            int column = TREE_COLUMNS[t];
            if (column >= columns) {
                continue;
            }
            int base = ground[column + tree[0].length() / 2];
            for (int row = 0; row < tree.length; row++) {
                int y = base + tree.length - 1 - row;
                for (int dx = 0; dx < tree[row].length(); dx++) {
                    char c = tree[row].charAt(dx);
                    if (c != '.') {
                        block(graphics, column + dx, y, height, c == '#' ? 0.85f : 0.95f);
                    }
                }
            }
        }
        floating(graphics, width * 0.06f, height * 0.24f, 15, 12);
        floating(graphics, width * 0.93f - 11, height * 0.36f, 11, -12);
        floating(graphics, width * 0.84f - 7, height * 0.16f, 7, 24);
        floating(graphics, width * 0.13f, height * 0.48f, 6, -6);
    }

    private static void block(GuiGraphicsExtractor graphics, int column, int row, int height, float opacity) {
        int x = column * BLOCK;
        int y = height - (row + 1) * BLOCK;
        graphics.fill(x + 1, y + 1, x + BLOCK - 1, y + BLOCK - 1, scenery(opacity));
    }

    private static void floating(GuiGraphicsExtractor graphics, float x, float y, int size, float degrees) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x + size / 2f, y + size / 2f);
        graphics.pose().rotate((float) Math.toRadians(degrees));
        graphics.fill(-size / 2, -size / 2, size - size / 2, size - size / 2, scenery(1f));
        graphics.pose().popMatrix();
    }

    private static int scenery(float opacity) {
        return withAlpha(0xFFFFFF, Math.round(9 * opacity));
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
