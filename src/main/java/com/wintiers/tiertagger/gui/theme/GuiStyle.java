package com.wintiers.tiertagger.gui.theme;

import net.minecraft.network.chat.Component;

public enum GuiStyle {
    WINTIERS("wintiers"),
    VANILLA("vanilla");

    private final String key;

    GuiStyle(String key) {
        this.key = key;
    }

    public Component displayName() {
        return Component.translatable("wintiers-tiertagger.gui_style." + key);
    }
}
