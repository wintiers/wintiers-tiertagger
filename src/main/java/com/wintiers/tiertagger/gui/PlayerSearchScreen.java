package com.wintiers.tiertagger.gui;

import com.wintiers.tiertagger.WinTiersTagger;
import com.wintiers.tiertagger.api.WinTiersApi;
import com.wintiers.tiertagger.compat.ScreenAccess;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class PlayerSearchScreen extends Screen {
    private final Screen parent;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);

    private EditBox nameBox;
    private Button searchButton;
    private StringWidget status;
    private boolean searching;

    public PlayerSearchScreen(Screen parent) {
        super(Component.translatable("wintiers-tiertagger.search.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        layout.addTitleHeader(title, font);

        LinearLayout contents = LinearLayout.vertical().spacing(6);
        contents.defaultCellSetting().alignHorizontallyCenter();
        contents.addChild(new StringWidget(Component.translatable("wintiers-tiertagger.search.label"), font));

        nameBox = new EditBox(font, 0, 0, 200, 20, Component.translatable("wintiers-tiertagger.search.label"));
        nameBox.setMaxLength(16);
        nameBox.setResponder(value -> updateButton());
        contents.addChild(nameBox);

        searchButton = contents.addChild(Button.builder(Component.translatable("wintiers-tiertagger.search.button"), button -> search())
                .width(200).build());
        status = contents.addChild(new StringWidget(200, 9, Component.empty(), font));

        layout.addToContents(contents);
        layout.addToFooter(Button.builder(CommonComponents.GUI_BACK, button -> onClose()).width(200).build());
        layout.visitWidgets(this::addRenderableWidget);
        repositionElements();
        setInitialFocus(nameBox);
        updateButton();
    }

    @Override
    protected void repositionElements() {
        layout.arrangeElements();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isConfirmation() && searchButton.active) {
            search();
            return true;
        }
        return super.keyPressed(event);
    }

    private void updateButton() {
        searchButton.active = !searching && WinTiersApi.isValidName(nameBox.getValue());
    }

    private void search() {
        String name = nameBox.getValue();
        searching = true;
        updateButton();
        showStatus(Component.translatable("wintiers-tiertagger.search.loading").withStyle(ChatFormatting.GRAY));

        WinTiersTagger.api().profile(name).whenComplete((profile, error) -> minecraft.execute(() -> {
            searching = false;
            updateButton();
            if (error != null) {
                WinTiersTagger.LOGGER.warn("Player search failed", error);
                showStatus(Component.translatable("wintiers-tiertagger.search.error").withStyle(ChatFormatting.RED));
            } else if (profile.isEmpty()) {
                showStatus(Component.translatable("wintiers-tiertagger.search.not_found", name).withStyle(ChatFormatting.RED));
            } else {
                ScreenAccess.open(minecraft, new PlayerProfileScreen(this, profile.get()));
            }
        }));
    }

    private void showStatus(Component message) {
        status.setMessage(message);
        repositionElements();
    }

    @Override
    public void onClose() {
        ScreenAccess.open(minecraft, parent);
    }
}
