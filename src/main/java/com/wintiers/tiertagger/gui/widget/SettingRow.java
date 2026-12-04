package com.wintiers.tiertagger.gui.widget;

import com.wintiers.tiertagger.gui.theme.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public final class SettingRow<T> extends AbstractButton {
    private static final int SWITCH_WIDTH = 18;
    private static final int SWITCH_HEIGHT = 10;

    private final List<T> values;
    private final Function<T, Component> names;
    private final Consumer<T> onChange;
    private final boolean toggle;
    private T value;

    private SettingRow(int width, Component label, List<T> values, T value, Function<T, Component> names, Consumer<T> onChange, boolean toggle) {
        super(0, 0, width, 18, label);
        this.values = values;
        this.value = value;
        this.names = names;
        this.onChange = onChange;
        this.toggle = toggle;
    }

    public static SettingRow<Boolean> toggle(int width, Component label, Component tooltip, boolean value, Consumer<Boolean> onChange) {
        SettingRow<Boolean> row = new SettingRow<>(width, label, List.of(false, true), value,
                on -> on ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF, onChange, true);
        row.setTooltip(Tooltip.create(tooltip));
        return row;
    }

    public static <T> SettingRow<T> cycle(int width, Component label, List<T> values, T value, Function<T, Component> names, Consumer<T> onChange) {
        return new SettingRow<>(width, label, values, values.contains(value) ? value : values.getFirst(), names, onChange, false);
    }

    @Override
    public void onPress(InputWithModifiers input) {
        int step = input.hasShiftDown() ? values.size() - 1 : 1;
        value = values.get((values.indexOf(value) + step) % values.size());
        onChange.accept(value);
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        Font font = Minecraft.getInstance().font;
        int x = getX();
        int y = getY();
        int right = x + getWidth();
        Theme.rounded(graphics, x, y, getWidth(), getHeight(), isHoveredOrFocused() ? Theme.PANEL_3 : Theme.PANEL_2);
        int textY = y + (getHeight() - font.lineHeight) / 2 + 1;
        graphics.text(font, getMessage(), x + 8, textY, Theme.TEXT, false);

        if (toggle) {
            boolean on = Boolean.TRUE.equals(value);
            int sx = right - 8 - SWITCH_WIDTH;
            int sy = y + (getHeight() - SWITCH_HEIGHT) / 2;
            Theme.rounded(graphics, sx, sy, SWITCH_WIDTH, SWITCH_HEIGHT, on ? Theme.GOLD : Theme.BORDER);
            int knob = SWITCH_HEIGHT - 4;
            int kx = on ? sx + SWITCH_WIDTH - 2 - knob : sx + 2;
            graphics.fill(kx, sy + 2, kx + knob, sy + 2 + knob, on ? Theme.GOLD_TEXT : Theme.MUTED);
        } else {
            Component name = names.apply(value);
            int arrowX = right - 8 - font.width("›");
            graphics.text(font, Component.literal("›"), arrowX, textY, Theme.MUTED_2, false);
            graphics.text(font, name, arrowX - 4 - font.width(name), textY, Theme.GOLD, false);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, CommonComponents.optionNameValue(getMessage(), names.apply(value)));
    }
}
