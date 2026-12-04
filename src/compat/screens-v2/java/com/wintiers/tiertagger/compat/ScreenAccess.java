package com.wintiers.tiertagger.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class ScreenAccess {
    private ScreenAccess() {
    }

    public static Screen current(Minecraft client) {
        return client.gui.screen();
    }

    public static void open(Minecraft client, Screen screen) {
        client.gui.setScreen(screen);
    }
}
