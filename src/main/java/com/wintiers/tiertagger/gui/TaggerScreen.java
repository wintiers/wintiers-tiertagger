package com.wintiers.tiertagger.gui;

import com.wintiers.tiertagger.WinTiersTagger;
import com.wintiers.tiertagger.compat.ScreenAccess;
import com.wintiers.tiertagger.config.TaggerConfig;
import com.wintiers.tiertagger.tier.GameModes;
import com.wintiers.tiertagger.tier.TierFormatter;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class TaggerScreen extends Screen {
    private static final int BUTTON_WIDTH = 150;

    private final Screen parent;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);

    public TaggerScreen(Screen parent) {
        super(Component.translatable("wintiers-tiertagger.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        TaggerConfig config = WinTiersTagger.config();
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
        rows.addChild(Button.builder(Component.translatable("wintiers-tiertagger.search"),
                button -> ScreenAccess.open(minecraft, new PlayerSearchScreen(this))).width(BUTTON_WIDTH).build());
        rows.addChild(Button.builder(Component.translatable("wintiers-tiertagger.clear_cache"),
                button -> WinTiersTagger.cache().clear()).width(BUTTON_WIDTH).build());

        layout.addToContents(grid);
        layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).width(200).build());
        layout.visitWidgets(this::addRenderableWidget);
        repositionElements();
    }

    private CycleButton<Boolean> toggle(String key, boolean value, java.util.function.Consumer<Boolean> setter) {
        return CycleButton.onOffBuilder(value)
                .withTooltip(current -> Tooltip.create(Component.translatable("wintiers-tiertagger.option." + key + ".tooltip")))
                .create(0, 0, BUTTON_WIDTH, 20, option(key), (button, current) -> setter.accept(current));
    }

    private static Component option(String key) {
        return Component.translatable("wintiers-tiertagger.option." + key);
    }

    @Override
    protected void repositionElements() {
        layout.arrangeElements();
    }

    @Override
    public void onClose() {
        WinTiersTagger.config().save();
        ScreenAccess.open(minecraft, parent);
    }
}
