package com.wintiers.tiertagger.gui;

import com.wintiers.tiertagger.WinTiersTagger;
import com.wintiers.tiertagger.compat.ScreenAccess;
import com.wintiers.tiertagger.config.TaggerConfig;
import com.wintiers.tiertagger.gui.theme.GuiStyle;
import com.wintiers.tiertagger.gui.theme.Theme;
import com.wintiers.tiertagger.gui.widget.Dropdown;
import com.wintiers.tiertagger.gui.widget.SettingRow;
import com.wintiers.tiertagger.gui.widget.ThemedButton;
import com.wintiers.tiertagger.tier.GameModes;
import com.wintiers.tiertagger.tier.TierFormatter;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Consumer;

public final class TaggerScreen extends Screen {
    private static final int BUTTON_WIDTH = 150;
    private static final int PANEL_WIDTH = 300;
    private static final int PADDING = 10;
    private static final int ROW_HEIGHT = 18;
    private static final int HEADER_HEIGHT = 18;

    private final Screen parent;
    private HeaderAndFooterLayout layout;
    private boolean rebuildPending;
    private Dropdown<?> dropdown;
    private int panelX;
    private int panelY;
    private int panelHeight;

    public TaggerScreen(Screen parent) {
        super(Component.translatable("wintiers-tiertagger.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        layout = null;
        dropdown = null;
        if (Theme.winTiers()) {
            initWinTiers();
        } else {
            initVanilla();
        }
    }

    private void initVanilla() {
        TaggerConfig config = WinTiersTagger.config();
        layout = new HeaderAndFooterLayout(this);
        layout.addTitleHeader(title, font);

        GridLayout grid = new GridLayout();
        grid.defaultCellSetting().paddingHorizontal(4).paddingBottom(4).alignHorizontallyCenter();
        GridLayout.RowHelper rows = grid.createRowHelper(2);

        rows.addChild(toggle("enabled", config.enabled(), config::setEnabled));
        rows.addChild(CycleButton.builder(TierFormatter::gameModeName, config.gameMode())
                .withValues(GameModes.selectable())
                .create(0, 0, BUTTON_WIDTH, 20, option("gamemode"), (button, value) -> config.setGameMode(value)));
        rows.addChild(toggle("fallback", config.fallbackToBest(), config::setFallbackToBest));
        rows.addChild(toggle("icons", config.showIcons(), config::setShowIcons));
        rows.addChild(toggle("tablist", config.showInTabList(), config::setShowInTabList));
        rows.addChild(toggle("menu_button", config.showMenuButton(), config::setShowMenuButton));
        rows.addChild(CycleButton.builder(GuiStyle::displayName, config.guiStyle())
                .withValues(GuiStyle.values())
                .withTooltip(value -> Tooltip.create(tooltip("gui_style")))
                .create(0, 0, BUTTON_WIDTH * 2 + 8, 20, option("gui_style"), (button, value) -> changeStyle(value)), 2);
        rows.addChild(Button.builder(Component.translatable("wintiers-tiertagger.search"), button -> openSearch())
                .width(BUTTON_WIDTH).build());
        rows.addChild(Button.builder(Component.translatable("wintiers-tiertagger.clear_cache"),
                button -> WinTiersTagger.cache().clear()).width(BUTTON_WIDTH).build());

        layout.addToContents(grid);
        layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).width(200).build());
        layout.visitWidgets(this::addRenderableWidget);
        layout.arrangeElements();
    }

    private void initWinTiers() {
        TaggerConfig config = WinTiersTagger.config();
        int rowWidth = PANEL_WIDTH - PADDING * 2;
        SettingRow<GuiStyle> style = SettingRow.dropdown(rowWidth, option("gui_style"), List.of(GuiStyle.values()),
                config.guiStyle(), GuiStyle::displayName, this::changeStyle, this::openDropdown);
        style.setTooltip(Tooltip.create(tooltip("gui_style")));
        List<AbstractWidget> rows = List.of(
                SettingRow.toggle(rowWidth, option("enabled"), tooltip("enabled"), config.enabled(), config::setEnabled),
                SettingRow.dropdown(rowWidth, option("gamemode"), GameModes.selectable(), config.gameMode(),
                        TierFormatter::gameModeName, config::setGameMode, this::openDropdown),
                SettingRow.toggle(rowWidth, option("fallback"), tooltip("fallback"), config.fallbackToBest(), config::setFallbackToBest),
                SettingRow.toggle(rowWidth, option("icons"), tooltip("icons"), config.showIcons(), config::setShowIcons),
                SettingRow.toggle(rowWidth, option("tablist"), tooltip("tablist"), config.showInTabList(), config::setShowInTabList),
                SettingRow.toggle(rowWidth, option("menu_button"), tooltip("menu_button"), config.showMenuButton(), config::setShowMenuButton),
                style);

        int gap = height >= 240 ? 2 : 1;
        panelHeight = PADDING + HEADER_HEIGHT + rows.size() * (ROW_HEIGHT + gap) + 6 + 20 + PADDING;
        panelX = (width - PANEL_WIDTH) / 2;
        panelY = Math.max(2, (height - panelHeight) / 2);

        int x = panelX + PADDING;
        int y = panelY + PADDING + HEADER_HEIGHT;
        for (AbstractWidget row : rows) {
            row.setPosition(x, y);
            addRenderableWidget(row);
            y += ROW_HEIGHT + gap;
        }

        y += 6;
        addRenderableWidget(new ThemedButton(x, y, 110, 20, Component.translatable("wintiers-tiertagger.search"),
                ThemedButton.Variant.GOLD, button -> openSearch()));
        addRenderableWidget(new ThemedButton(x + 114, y, 96, 20, Component.translatable("wintiers-tiertagger.clear_cache"),
                ThemedButton.Variant.DARK, button -> WinTiersTagger.cache().clear()));
        addRenderableWidget(new ThemedButton(x + 214, y, rowWidth - 214, 20, CommonComponents.GUI_DONE,
                ThemedButton.Variant.DARK, button -> onClose()));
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
            Theme.rounded(graphics, panelX, panelY, PANEL_WIDTH, panelHeight, Theme.PANEL);
            Theme.header(graphics, font, panelX + PADDING, panelY + PADDING, Component.translatable("wintiers-tiertagger.settings"));
        }
        if (dropdown == null) {
            super.extractRenderState(graphics, mouseX, mouseY, partialTick);
            return;
        }
        super.extractRenderState(graphics, -1, -1, partialTick);
        dropdown.extract(graphics, font, mouseX, mouseY);
    }

    private <T> void openDropdown(SettingRow<T> row) {
        dropdown = new Dropdown<>(row, font, height);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (dropdown != null) {
            dropdown.click(event.x(), event.y());
            dropdown = null;
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void tick() {
        if (rebuildPending) {
            rebuildPending = false;
            rebuildWidgets();
        }
    }

    private void changeStyle(GuiStyle style) {
        WinTiersTagger.config().setGuiStyle(style);
        rebuildPending = true;
    }

    private void openSearch() {
        ScreenAccess.open(minecraft, new PlayerSearchScreen(this));
    }

    private CycleButton<Boolean> toggle(String key, boolean value, Consumer<Boolean> setter) {
        return CycleButton.onOffBuilder(value)
                .withTooltip(current -> Tooltip.create(tooltip(key)))
                .create(0, 0, BUTTON_WIDTH, 20, option(key), (button, current) -> setter.accept(current));
    }

    private static Component option(String key) {
        return Component.translatable("wintiers-tiertagger.option." + key);
    }

    private static Component tooltip(String key) {
        return Component.translatable("wintiers-tiertagger.option." + key + ".tooltip");
    }

    @Override
    public void onClose() {
        if (dropdown != null) {
            dropdown = null;
            return;
        }
        WinTiersTagger.config().save();
        ScreenAccess.open(minecraft, parent);
    }
}
