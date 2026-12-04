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
    private static final String TITLE_KEY = "wintiers-tiertagger.title";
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
        List<AbstractWidget> widgets = Screens.getWidgets(screen);
        widgets.removeIf(MenuButton::isOwn);

        SpriteIconButton button = SpriteIconButton.builder(Component.translatable(TITLE_KEY),
                        pressed -> ScreenAccess.open(client, new TaggerScreen(screen)), true)
                .sprite(SPRITE, 16, 16)
                .size(SIZE, SIZE)
                .withTootip()
                .build();

        Optional<AbstractWidget> anchor = widgets.stream().filter(widget -> hasKey(widget, ANCHOR_KEY)).findFirst();
        if (anchor.isPresent()) {
            AbstractWidget target = anchor.get();
            int x = target.getRight() + GAP;
            while (x + SIZE <= width && isTaken(widgets, x, target.getY())) {
                x += SIZE + GAP;
            }
            if (x + SIZE > width) {
                x = target.getX() - GAP - SIZE;
                while (x >= 0 && isTaken(widgets, x, target.getY())) {
                    x -= SIZE + GAP;
                }
            }
            button.setPosition(x, target.getY());
        } else {
            button.setPosition(width - SIZE - GAP, GAP);
        }
        widgets.add(button);
    }

    private static boolean isTaken(List<AbstractWidget> widgets, int x, int y) {
        return widgets.stream().anyMatch(widget -> widget.visible
                && widget.getX() < x + SIZE && widget.getRight() > x
                && widget.getY() < y + SIZE && widget.getBottom() > y);
    }

    private static boolean isOwn(AbstractWidget widget) {
        return widget instanceof SpriteIconButton && hasKey(widget, TITLE_KEY);
    }

    private static boolean hasKey(AbstractWidget widget, String key) {
        return widget.getMessage().getContents() instanceof TranslatableContents contents && key.equals(contents.getKey());
    }
}
