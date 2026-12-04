package com.wintiers.tiertagger.gui;

import com.wintiers.tiertagger.WinTiersTagger;
import com.wintiers.tiertagger.compat.ScreenAccess;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Optional;

public final class MenuButton {
    private static final Identifier SPRITE = WinTiersTagger.id("menu_button");
    private static final String ANCHOR_KEY = "options.credits_and_attribution";
    private static final int SIZE = 20;
    private static final int GAP = 4;

    private MenuButton() {
    }

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof OptionsScreen && WinTiersTagger.config().showMenuButton()) {
                add(client, screen, width);
            }
        });
    }

    private static void add(Minecraft client, Screen screen, int width) {
        List<AbstractWidget> buttons = Screens.getWidgets(screen);
        SpriteIconButton button = SpriteIconButton.builder(Component.translatable("wintiers-tiertagger.title"),
                        pressed -> ScreenAccess.open(client, new TaggerScreen(screen)), true)
                .sprite(SPRITE, 16, 16)
                .size(SIZE, SIZE)
                .withTootip()
                .build();

        Optional<AbstractWidget> anchor = buttons.stream().filter(MenuButton::isAnchor).findFirst();
        if (anchor.isPresent()) {
            button.setPosition(anchor.get().getRight() + GAP, anchor.get().getY());
        } else {
            button.setPosition(width - SIZE - GAP, GAP);
        }
        buttons.add(button);
    }

    private static boolean isAnchor(AbstractWidget widget) {
        return widget.getMessage().getContents() instanceof TranslatableContents contents && ANCHOR_KEY.equals(contents.getKey());
    }
}
