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
    private final Consumer<SettingRow<T>> opener;
    private T value;

    private SettingRow(int width, Component label, List<T> values, T value, Function<T, Component> names, Consumer<T> onChange,
                       Consumer<SettingRow<T>> opener) {
        super(0, 0, width, 18, label);
        this.values = values;
        this.value = values.contains(value) ? value : values.getFirst();
        this.names = names;
        this.onChange = onChange;
        this.opener = opener;
    }

    public static SettingRow<Boolean> toggle(int width, Component label, Component tooltip, boolean value, Consumer<Boolean> onChange) {
        SettingRow<Boolean> row = new SettingRow<>(width, label, List.of(false, true), value,
                on -> on ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF, onChange, null);
        row.setTooltip(Tooltip.create(tooltip));
        return row;
    }

    public static <T> SettingRow<T> dropdown(int width, Component label, List<T> values, T value, Function<T, Component> names,
                                             Consumer<T> onChange, Consumer<SettingRow<T>> opener) {
        return new SettingRow<>(width, label, values, value, names, onChange, opener);
    }

    public List<T> values() {
        return values;
    }

    public T value() {
        return value;
    }

    public Component name(T option) {
        return names.apply(option);
    }

    public void select(T option) {
        value = option;
        onChange.accept(option);
    }

    @Override
    public void onPress(InputWithModifiers input) {
        if (opener != null) {
            opener.accept(this);
        } else {
            select(values.get((values.indexOf(value) + 1) % values.size()));
        }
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

        if (opener == null) {
            boolean on = Boolean.TRUE.equals(value);
            int sx = right - 8 - SWITCH_WIDTH;
            int sy = y + (getHeight() - SWITCH_HEIGHT) / 2;
            Theme.rounded(graphics, sx, sy, SWITCH_WIDTH, SWITCH_HEIGHT, on ? Theme.GOLD : Theme.BORDER);
            int knob = SWITCH_HEIGHT - 4;
            int kx = on ? sx + SWITCH_WIDTH - 2 - knob : sx + 2;
            graphics.fill(kx, sy + 2, kx + knob, sy + 2 + knob, on ? Theme.GOLD_TEXT : Theme.MUTED);
            return;
        }
        int boxWidth = Math.max(70, font.width(names.apply(value)) + 22);
        int bx = right - 4 - boxWidth;
        Theme.rounded(graphics, bx, y + 3, boxWidth, getHeight() - 6, Theme.BACKGROUND);
        graphics.text(font, names.apply(value), bx + 6, textY, Theme.GOLD, false);
        Theme.chevron(graphics, bx + boxWidth - 11, y + getHeight() / 2 - 1, Theme.MUTED);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, CommonComponents.optionNameValue(getMessage(), names.apply(value)));
    }
}
