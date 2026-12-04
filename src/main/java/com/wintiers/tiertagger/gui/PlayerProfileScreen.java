package com.wintiers.tiertagger.gui;

import com.wintiers.tiertagger.WinTiersTagger;
import com.wintiers.tiertagger.api.GameMode;
import com.wintiers.tiertagger.api.PlayerProfile;
import com.wintiers.tiertagger.api.PlayerTiers;
import com.wintiers.tiertagger.api.WinTiersApi;
import com.wintiers.tiertagger.compat.ScreenAccess;
import com.wintiers.tiertagger.gui.theme.Theme;
import com.wintiers.tiertagger.gui.widget.ThemedButton;
import com.wintiers.tiertagger.tier.GameModes;
import com.wintiers.tiertagger.tier.Tier;
import com.wintiers.tiertagger.tier.TierFormatter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerSkinWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.PlayerSkin;

import java.net.URI;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

public final class PlayerProfileScreen extends Screen {
    private static final Map<String, Integer> TITLE_COLORS = Map.of(
            "Combat Grandmaster", 0xB575D3,
            "Combat Master", 0xFCD059,
            "Combat Ace", 0xFCD059,
            "Combat Specialist", 0xB2B1B1,
            "Combat Cadet", 0xABABAB,
            "Combat Novice", 0xA97C75,
            "Rookie", 0xA37772);
    private static final Map<Tier, Integer> POINTS = Map.of(
            Tier.HT1, 60, Tier.LT1, 45, Tier.HT2, 30, Tier.LT2, 20, Tier.HT3, 10,
            Tier.LT3, 6, Tier.HT4, 4, Tier.LT4, 3, Tier.HT5, 2, Tier.LT5, 1);

    private static final int MAX_WIDTH = 420;
    private static final int MODEL_WIDTH = 112;
    private static final float MODEL_FILL = 0.97f * 2f / 2.125f * 1.021f;
    private static final int COLUMN_GAP = 14;
    private static final int BODY_HEIGHT = 184;
    private static final int TIER_ROW_HEIGHT = 16;
    private static final int STAT_GAP = 26;
    private static final int PANEL_PADDING = 8;
    private static final int FOOTER_HEIGHT = 30;

    private final Screen parent;
    private final PlayerProfile profile;
    private final List<Row> rows;
    private final int accent;
    private volatile Supplier<PlayerSkin> skin;

    private int left;
    private int contentWidth;
    private int top;
    private int rightX;
    private int rightWidth;

    private record Row(GameMode mode, Tier tier) {
    }

    public PlayerProfileScreen(Screen parent, PlayerProfile profile) {
        super(Component.literal(profile.name()));
        this.parent = parent;
        this.profile = profile;
        this.accent = TITLE_COLORS.getOrDefault(profile.title(), 0xFFFFFF);
        this.rows = sortedRows(profile);
        PlayerSkin fallback = DefaultPlayerSkin.get(profile.uuid());
        this.skin = () -> fallback;
        loadSkin();
    }

    private static List<Row> sortedRows(PlayerProfile profile) {
        List<Row> rows = new ArrayList<>();
        for (GameMode mode : GameModes.all()) {
            rows.add(new Row(mode, profile.tiers().get(mode.id())));
        }
        rows.sort(Comparator.comparingInt(row -> row.tier() == null ? Integer.MAX_VALUE : row.tier().ordinal()));
        return rows;
    }

    private void loadSkin() {
        Minecraft client = Minecraft.getInstance();
        CompletableFuture.supplyAsync(() -> client.services().profileResolver().fetchById(profile.uuid()))
                .thenAcceptAsync(result -> result.ifPresent(gameProfile -> skin = client.getSkinManager().createLookup(gameProfile, false)), client)
                .exceptionally(error -> {
                    WinTiersTagger.LOGGER.debug("Could not load the skin of {}", profile.name(), error);
                    return null;
                });
    }

    @Override
    protected void init() {
        WinTiersTagger.cache().put(profile.uuid(), new PlayerTiers(profile.name(), profile.region(), profile.tiers()));

        contentWidth = Math.min(width - 20, MAX_WIDTH);
        left = (width - contentWidth) / 2;
        top = Math.max(6, (height - BODY_HEIGHT - FOOTER_HEIGHT) / 2);
        rightX = left + MODEL_WIDTH + COLUMN_GAP;
        rightWidth = contentWidth - MODEL_WIDTH - COLUMN_GAP;

        int modelHeight = Math.round(BODY_HEIGHT / MODEL_FILL);
        PlayerSkinWidget model = new PlayerSkinWidget(MODEL_WIDTH, modelHeight, minecraft.getEntityModels(), () -> skin.get());
        int modelCenter = Theme.winTiers() ? (BODY_HEIGHT + FOOTER_HEIGHT) / 2 : BODY_HEIGHT / 2;
        model.setPosition(left, top + modelCenter - modelHeight / 2);
        model.setTooltip(Tooltip.create(Component.translatable("wintiers-tiertagger.profile.drag")));
        addRenderableWidget(model);

        int footerY = top + BODY_HEIGHT + 10;
        int backWidth = 90;
        addRenderableWidget(new ThemedButton(rightX, footerY, rightWidth - backWidth - 6, 20, Component.translatable("wintiers-tiertagger.profile.website"),
                ThemedButton.Variant.GOLD,
                button -> ConfirmLinkScreen.confirmLinkNow(this, URI.create(WinTiersApi.WEBSITE + "/" + profile.name()))));
        addRenderableWidget(new ThemedButton(rightX + rightWidth - backWidth, footerY, backWidth, 20, CommonComponents.GUI_BACK,
                ThemedButton.Variant.DARK, button -> onClose()));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        boolean themed = Theme.winTiers();
        if (themed) {
            Theme.rounded(graphics, left - PANEL_PADDING, top - PANEL_PADDING, contentWidth + PANEL_PADDING * 2,
                    BODY_HEIGHT + FOOTER_HEIGHT + PANEL_PADDING * 2, Theme.PANEL);
        }
        int y = top;

        graphics.text(font, Component.literal(profile.title()), rightX, y, 0xFF000000 | accent, !themed);
        y += 12;
        Component name = Component.literal(profile.name()).withStyle(style -> style.withBold(true));
        Theme.scaledText(graphics, font, name, rightX, y, 2f, Theme.TEXT, !themed);
        if (profile.region() != null) {
            Component region = Component.literal(profile.region());
            int chipX = rightX + font.width(name) * 2 + 8;
            int chipWidth = font.width(region) + 8;
            Theme.rounded(graphics, chipX, y + 3, chipWidth, 11, themed ? Theme.PANEL_3 : 0x66000000);
            graphics.text(font, region, chipX + 4, y + 5, Theme.SOFT, !themed);
        }

        y = top + 36;
        stats(graphics, y, themed);

        Theme.fadingLine(graphics, rightX, top + 74, rightWidth);
        graphics.text(font, Component.translatable("wintiers-tiertagger.profile.tiers"), rightX, top + 84, muted(themed), !themed);

        int columnWidth = (rightWidth - 4) / 2;
        for (int i = 0; i < rows.size(); i++) {
            int rowX = rightX + (i % 2) * (columnWidth + 4);
            int rowY = top + 96 + (i / 2) * (TIER_ROW_HEIGHT + 2);
            tierRow(graphics, rows.get(i), rowX, rowY, columnWidth, themed);
        }

        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    private void stats(GuiGraphicsExtractor graphics, int y, boolean themed) {
        long ranked = rows.stream().filter(row -> row.tier() != null).count();
        Tier best = rows.isEmpty() ? null : rows.getFirst().tier();
        String[][] stats = {
                {String.valueOf(profile.points()), "points"},
                {ranked + "/" + rows.size(), "ranked_in"},
                {best == null ? "—" : best.name(), "best"},
                {profile.position() == null ? "—" : "#" + profile.position(), "rank"},
        };
        int x = rightX;
        for (int i = 0; i < stats.length; i++) {
            Component value = Component.literal(stats[i][0]).withStyle(style -> style.withBold(true));
            Component label = Component.translatable("wintiers-tiertagger.profile.stat." + stats[i][1]);
            if (i > 0) {
                graphics.fill(x - STAT_GAP / 2, y, x - STAT_GAP / 2 + 1, y + 28, themed ? Theme.DIVIDER : 0x33FFFFFF);
            }
            Theme.scaledText(graphics, font, value, x, y, 2f, Theme.TEXT, !themed);
            graphics.text(font, label, x, y + 20, muted(themed), !themed);
            x += Math.max(font.width(value) * 2, font.width(label)) + STAT_GAP;
        }
    }

    private void tierRow(GuiGraphicsExtractor graphics, Row row, int x, int y, int width, boolean themed) {
        Tier tier = row.tier();
        Theme.rounded(graphics, x, y, width, TIER_ROW_HEIGHT, themed ? Theme.ROW : 0x44000000);
        int textY = y + (TIER_ROW_HEIGHT - 8) / 2;
        graphics.text(font, TierFormatter.icon(row.mode().id()), x + 4, textY, tier == null ? 0x73FFFFFF : 0xFFFFFFFF, false);
        graphics.text(font, Component.literal(row.mode().name()), x + 16, textY, tier == null ? (themed ? 0x73FFFFFF : 0xFF8A8A8A) : Theme.TEXT, !themed);

        int pillWidth = 24;
        int pillX = x + width - 4 - pillWidth;
        if (tier == null) {
            graphics.text(font, Component.literal("—"), pillX + (pillWidth - font.width("—")) / 2, textY, muted(themed), !themed);
            return;
        }
        int color = tierColor(tier);
        boolean high = tier.name().startsWith("HT");
        Theme.rounded(graphics, pillX, y + 3, pillWidth, TIER_ROW_HEIGHT - 6, high ? 0xFF000000 | color : Theme.withAlpha(color, 0x33));
        Component label = Component.literal(tier.name());
        graphics.text(font, label, pillX + (pillWidth - font.width(label) + 1) / 2, y + 4, high ? Theme.BACKGROUND : 0xFF000000 | color, false);

        Component points = Component.literal("+" + POINTS.get(tier));
        graphics.text(font, points, pillX - 5 - font.width(points), textY, muted(themed), !themed);
    }

    private static int muted(boolean themed) {
        return themed ? Theme.MUTED_2 : 0xFFA8A8A8;
    }

    private static int tierColor(Tier tier) {
        return switch (tier.name().charAt(2)) {
            case '1' -> 0xFFCC1A;
            case '2' -> 0xC8CFDC;
            case '3' -> 0xC9822F;
            default -> 0x6B7280;
        };
    }

    @Override
    public void onClose() {
        ScreenAccess.open(minecraft, parent);
    }
}
