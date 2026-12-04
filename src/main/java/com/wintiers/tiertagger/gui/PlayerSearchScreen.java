package com.wintiers.tiertagger.gui;

import com.wintiers.tiertagger.WinTiersTagger;
import com.wintiers.tiertagger.api.WinTiersApi;
import com.wintiers.tiertagger.compat.ScreenAccess;
import com.wintiers.tiertagger.gui.theme.Theme;
import com.wintiers.tiertagger.gui.widget.ThemedButton;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class PlayerSearchScreen extends Screen {
    private static final int PANEL_WIDTH = 240;
    private static final int PADDING = 10;
    private static final int HEADER_HEIGHT = 18;

    private final Screen parent;
    private HeaderAndFooterLayout layout;

    private EditBox nameBox;
    private ThemedButton searchButton;
    private Component status = Component.empty();
    private StringWidget statusWidget;
    private boolean searching;
    private int panelX;
    private int panelY;
    private int panelHeight;

    public PlayerSearchScreen(Screen parent) {
        super(Component.translatable("wintiers-tiertagger.search.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        String previous = nameBox == null ? "" : nameBox.getValue();
        layout = null;
        statusWidget = null;
        if (Theme.winTiers()) {
            initWinTiers();
        } else {
            initVanilla();
        }
        nameBox.setValue(previous);
        nameBox.setMaxLength(16);
        nameBox.setResponder(value -> updateButton());
        setInitialFocus(nameBox);
        updateButton();
    }

    private void initVanilla() {
        layout = new HeaderAndFooterLayout(this);
        layout.addTitleHeader(title, font);

        LinearLayout contents = LinearLayout.vertical().spacing(6);
        contents.defaultCellSetting().alignHorizontallyCenter();
        contents.addChild(new StringWidget(Component.translatable("wintiers-tiertagger.search.label"), font));
        nameBox = contents.addChild(new EditBox(font, 0, 0, 200, 20, Component.translatable("wintiers-tiertagger.search.label")));
        searchButton = contents.addChild(new ThemedButton(200, Component.translatable("wintiers-tiertagger.search.button"),
                ThemedButton.Variant.GOLD, button -> search()));
        statusWidget = contents.addChild(new StringWidget(200, 9, status, font));

        layout.addToContents(contents);
        layout.addToFooter(new ThemedButton(200, CommonComponents.GUI_BACK, ThemedButton.Variant.DARK, button -> onClose()));
        layout.visitWidgets(this::addRenderableWidget);
        layout.arrangeElements();
    }

    private void initWinTiers() {
        int inner = PANEL_WIDTH - PADDING * 2;
        panelHeight = PADDING + HEADER_HEIGHT + 12 + 20 + 6 + 20 + 4 + 12 + 4 + 20 + PADDING;
        panelX = (width - PANEL_WIDTH) / 2;
        panelY = Math.max(2, (height - panelHeight) / 2);
        int x = panelX + PADDING;
        int y = panelY + PADDING + HEADER_HEIGHT + 12;

        nameBox = new EditBox(font, x + 6, y + 6, inner - 12, 10, Component.translatable("wintiers-tiertagger.search.label"));
        nameBox.setBordered(false);
        nameBox.setTextColor(Theme.TEXT);
        addRenderableWidget(nameBox);
        y += 26;
        searchButton = addRenderableWidget(new ThemedButton(x, y, inner, 20, Component.translatable("wintiers-tiertagger.search.button"),
                ThemedButton.Variant.GOLD, button -> search()));
        y += 20 + 4 + 12 + 4;
        addRenderableWidget(new ThemedButton(x, y, inner, 20, CommonComponents.GUI_BACK, ThemedButton.Variant.DARK, button -> onClose()));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (Theme.winTiers()) {
            Theme.background(graphics, width, height, Theme.GOLD);
        } else {
            super.extractBackground(graphics, mouseX, mouseY, partialTick);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (layout == null) {
            int x = panelX + PADDING;
            int inner = PANEL_WIDTH - PADDING * 2;
            Theme.rounded(graphics, panelX, panelY, PANEL_WIDTH, panelHeight, Theme.PANEL);
            Theme.header(graphics, font, x, panelY + PADDING, title);
            int y = panelY + PADDING + HEADER_HEIGHT;
            graphics.text(font, Component.translatable("wintiers-tiertagger.search.label"), x, y, Theme.MUTED, false);
            y += 12;
            Theme.rounded(graphics, x, y, inner, 20, nameBox.isFocused() ? Theme.GOLD : Theme.BORDER);
            Theme.rounded(graphics, x + 1, y + 1, inner - 2, 18, Theme.BACKGROUND);
            int statusY = y + 26 + 20 + 6;
            graphics.text(font, status, x + (inner - font.width(status)) / 2, statusY, Theme.SOFT, false);
        }
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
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
                showStatus(Component.empty());
                ScreenAccess.open(minecraft, new PlayerProfileScreen(this, profile.get()));
            }
        }));
    }

    private void showStatus(Component message) {
        status = message;
        if (statusWidget != null) {
            statusWidget.setMessage(message);
            layout.arrangeElements();
        }
    }

    @Override
    public void onClose() {
        ScreenAccess.open(minecraft, parent);
    }
}
