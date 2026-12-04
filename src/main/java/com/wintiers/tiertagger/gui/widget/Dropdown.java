package com.wintiers.tiertagger.gui.widget;

import com.wintiers.tiertagger.gui.theme.Theme;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class Dropdown<T> {
    private static final int ITEM_HEIGHT = 12;
    private static final int PADDING = 2;

    private final SettingRow<T> row;
    private final List<T> options;
    private final int x;
    private final int y;
    private final int width;
    private final int height;

    public Dropdown(SettingRow<T> row, Font font, int screenHeight) {
        this.row = row;
        this.options = row.values();
        int widest = 0;
        for (T option : options) {
            widest = Math.max(widest, font.width(row.name(option)));
        }
        this.width = Math.max(96, widest + 20);
        this.height = options.size() * ITEM_HEIGHT + PADDING * 2;
        this.x = row.getX() + row.getWidth() - 4 - width;
        int below = row.getBottom() + 1;
        int above = row.getY() - 1 - height;
        if (below + height <= screenHeight - 2) {
            this.y = below;
        } else if (above >= 2) {
            this.y = above;
        } else {
            this.y = Math.max(2, screenHeight - 2 - height);
        }
    }

    public boolean contains(double mouseX, double mouseY) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    public void click(double mouseX, double mouseY) {
        int index = indexAt(mouseX, mouseY);
        if (index >= 0) {
            row.select(options.get(index));
        }
    }

    private int indexAt(double mouseX, double mouseY) {
        if (!contains(mouseX, mouseY)) {
            return -1;
        }
        int index = (int) ((mouseY - y - PADDING) / ITEM_HEIGHT);
        return index >= 0 && index < options.size() ? index : -1;
    }

    public void extract(GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY) {
        graphics.nextStratum();
        Theme.rounded(graphics, x - 1, y - 1, width + 2, height + 2, Theme.BORDER);
        Theme.rounded(graphics, x, y, width, height, Theme.PANEL_3);
        int hovered = indexAt(mouseX, mouseY);
        for (int i = 0; i < options.size(); i++) {
            T option = options.get(i);
            int itemY = y + PADDING + i * ITEM_HEIGHT;
            boolean selected = option.equals(row.value());
            if (i == hovered) {
                Theme.rounded(graphics, x + 2, itemY, width - 4, ITEM_HEIGHT, Theme.ROW_HOVER);
            }
            int color = selected ? Theme.GOLD : i == hovered ? Theme.TEXT : Theme.SOFT;
            Component name = row.name(option);
            graphics.text(font, name, x + 8, itemY + 2, color, false);
            if (selected) {
                Theme.check(graphics, x + width - 13, itemY + 3, Theme.GOLD);
            }
        }
    }
}
