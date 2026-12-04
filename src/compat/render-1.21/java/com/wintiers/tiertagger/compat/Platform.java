package com.wintiers.tiertagger.compat;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class Platform {
    private Platform() {
    }

    public static KeyMapping registerKey(KeyMapping key) {
        return KeyBindingHelper.registerKeyBinding(key);
    }

    public static List<AbstractWidget> widgets(Screen screen) {
        return Screens.getButtons(screen);
    }

    public static void overlay(LocalPlayer player, Component message) {
        player.displayClientMessage(message, true);
    }
}
