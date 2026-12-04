package com.wintiers.tiertagger.gui;

import com.wintiers.tiertagger.WinTiersTagger;
import com.wintiers.tiertagger.api.GameMode;
import com.wintiers.tiertagger.api.PlayerProfile;
import com.wintiers.tiertagger.api.PlayerTiers;
import com.wintiers.tiertagger.api.WinTiersApi;
import com.wintiers.tiertagger.compat.ScreenAccess;
import com.wintiers.tiertagger.tier.GameModes;
import com.wintiers.tiertagger.tier.Tier;
import com.wintiers.tiertagger.tier.TierFormatter;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.net.URI;
import java.util.Map;

public final class PlayerProfileScreen extends Screen {
    private static final Map<String, Integer> TITLE_COLORS = Map.of(
            "Combat Grandmaster", 0xB575D3,
            "Combat Master", 0xFCD059,
            "Combat Ace", 0xFCD059,
            "Combat Specialist", 0xB2B1B1,
            "Combat Cadet", 0xABABAB,
            "Combat Novice", 0xA97C75,
            "Rookie", 0xA37772);

    private final Screen parent;
    private final PlayerProfile profile;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this, 33, 33);

    public PlayerProfileScreen(Screen parent, PlayerProfile profile) {
        super(Component.literal(profile.name()));
        this.parent = parent;
        this.profile = profile;
    }

    @Override
    protected void init() {
        WinTiersTagger.cache().put(profile.uuid(), new PlayerTiers(profile.name(), profile.region(), profile.tiers()));
        layout.addTitleHeader(title, font);

        LinearLayout contents = LinearLayout.vertical().spacing(4);
        contents.defaultCellSetting().alignHorizontallyCenter();
        contents.addChild(new StringWidget(summary(), font));
        contents.addChild(new StringWidget(position(), font));
        contents.addChild(SpacerElement.height(6));
        contents.addChild(tiers());

        layout.addToContents(contents);
        LinearLayout footer = layout.addToFooter(LinearLayout.horizontal().spacing(8));
        footer.addChild(Button.builder(Component.translatable("wintiers-tiertagger.profile.website"),
                button -> ConfirmLinkScreen.confirmLinkNow(this, URI.create(WinTiersApi.WEBSITE + "/" + profile.name()))).width(150).build());
        footer.addChild(Button.builder(CommonComponents.GUI_BACK, button -> onClose()).width(150).build());
        layout.visitWidgets(this::addRenderableWidget);
        repositionElements();
    }

    private Component summary() {
        MutableComponent line = Component.literal(profile.title()).withColor(TITLE_COLORS.getOrDefault(profile.title(), 0xFFFFFF));
        line.append(Component.literal("  ·  ").withStyle(ChatFormatting.DARK_GRAY))
                .append(Component.translatable("wintiers-tiertagger.profile.points", profile.points()).withStyle(ChatFormatting.WHITE));
        if (profile.region() != null) {
            line.append(Component.literal("  ·  ").withStyle(ChatFormatting.DARK_GRAY))
                    .append(Component.literal(profile.region()).withStyle(ChatFormatting.GRAY));
        }
        return line;
    }

    private Component position() {
        if (profile.position() == null) {
            return Component.translatable("wintiers-tiertagger.profile.unranked").withStyle(ChatFormatting.GRAY);
        }
        return Component.translatable("wintiers-tiertagger.profile.position", profile.position(), profile.rankedPlayers())
                .withStyle(ChatFormatting.GRAY);
    }

    private GridLayout tiers() {
        GridLayout grid = new GridLayout().columnSpacing(16).rowSpacing(4);
        GridLayout.RowHelper rows = grid.createRowHelper(2);
        for (GameMode mode : GameModes.all()) {
            Tier tier = profile.tiers().get(mode.id());
            MutableComponent line = Component.empty()
                    .append(TierFormatter.icon(mode.id()))
                    .append(Component.literal(" " + mode.name() + "  ").withStyle(ChatFormatting.WHITE))
                    .append(tier == null ? Component.literal("—").withStyle(ChatFormatting.DARK_GRAY) : TierFormatter.tier(tier));
            rows.addChild(new StringWidget(130, 10, line, font));
        }
        return grid;
    }

    @Override
    protected void repositionElements() {
        layout.arrangeElements();
    }

    @Override
    public void onClose() {
        ScreenAccess.open(minecraft, parent);
    }
}
