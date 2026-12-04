package com.wintiers.tiertagger.tier;

import com.wintiers.tiertagger.WinTiersTagger;
import com.wintiers.tiertagger.api.GameMode;
import com.wintiers.tiertagger.api.PlayerTiers;
import com.wintiers.tiertagger.config.TaggerConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class TierFormatter {
    private static final FontDescription ICON_FONT = new FontDescription.Resource(WinTiersTagger.id("icons"));
    private static final Style ICON_STYLE = Style.EMPTY.withFont(ICON_FONT).withColor(0xFFFFFF).withShadowColor(0);
    private static final int POTION_COLOR = 0xF82423;
    private static final Map<String, String> ICONS = Map.of(
            "vanilla", "\uE0E0\uE000\uE0E1",
            "uhc", "\uE0E2\uE001",
            "nethop", "\uE0E7\uE004\uE0E8",
            "smp", "\uE0E7\uE005\uE0E8",
            "sword", "\uE006",
            "axe", "\uE0E8\uE007\uE0E9",
            "mace", "\uE008",
            "spearmace", "\uE009",
            "cart", "\uE0E8\uE00A\uE0E9");

    private TierFormatter() {
    }

    public record Placement(String gameMode, Tier tier) {
    }

    public static Component decorate(UUID uuid, Component name) {
        TaggerConfig config = WinTiersTagger.config();
        if (config == null || !config.enabled()) {
            return name;
        }
        return WinTiersTagger.cache().get(uuid)
                .flatMap(tiers -> choose(tiers, config))
                .<Component>map(placement -> prefix(placement, config.showIcons()).append(name))
                .orElse(name);
    }

    public static Optional<Placement> choose(PlayerTiers tiers, TaggerConfig config) {
        String mode = config.gameMode();
        if (!TaggerConfig.BEST_TIER.equals(mode)) {
            Tier tier = tiers.tiers().get(mode);
            if (tier != null) {
                return Optional.of(new Placement(mode, tier));
            }
            if (!config.fallbackToBest()) {
                return Optional.empty();
            }
        }
        return best(tiers.tiers());
    }

    public static Optional<Placement> best(Map<String, Tier> tiers) {
        Placement best = null;
        for (GameMode mode : GameModes.all()) {
            Tier tier = tiers.get(mode.id());
            if (tier != null && (best == null || tier.isBetterThan(best.tier()))) {
                best = new Placement(mode.id(), tier);
            }
        }
        return Optional.ofNullable(best);
    }

    public static MutableComponent prefix(Placement placement, boolean withIcon) {
        MutableComponent prefix = Component.empty();
        if (withIcon) {
            prefix.append(icon(placement.gameMode())).append(" ");
        }
        return prefix.append(tier(placement.tier()))
                .append(Component.literal(" | ").withStyle(ChatFormatting.GRAY));
    }

    public static MutableComponent tier(Tier tier) {
        return Component.literal(tier.name()).withColor(tier.color());
    }

    public static MutableComponent icon(String gameMode) {
        if ("pot".equals(gameMode)) {
            return Component.empty()
                    .append(Component.literal("\uE0E4\uE002").withStyle(ICON_STYLE.withColor(POTION_COLOR)))
                    .append(Component.literal("\uE0E5\uE003\uE0E6").withStyle(ICON_STYLE));
        }
        String glyph = ICONS.get(gameMode);
        return glyph == null ? Component.empty() : Component.literal(glyph).withStyle(ICON_STYLE);
    }

    public static Component gameModeName(String id) {
        if (TaggerConfig.BEST_TIER.equals(id)) {
            return Component.translatable("wintiers-tiertagger.gamemode.best");
        }
        return GameModes.find(id).<Component>map(mode -> Component.literal(mode.name())).orElse(Component.literal(id));
    }
}
