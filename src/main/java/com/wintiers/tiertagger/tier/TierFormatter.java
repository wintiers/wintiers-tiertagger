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
            "nethop", "\uE0E7\uE004",
            "smp", "\uE0E7\uE005",
            "sword", "\uE006",
            "axe", "\uE007\uE0E8",
            "mace", "\uE008",
            "spearmace", "\uE009",
            "cart", "\uE00A");

    private TierFormatter() {
    }

    public record Placement(String gameMode, Tier tier) {
    }

    public static Component decorate(UUID uuid, Component name) {
        return prefixFor(uuid).<Component>map(prefix -> Component.empty().append(prefix).append(name)).orElse(name);
    }

    /** The "icon tier | " text to put in front of a player's name, if the mod is on and the player has a tier to show. */
    public static Optional<Component> prefixFor(UUID uuid) {
        TaggerConfig config = WinTiersTagger.config();
        if (config == null || !config.enabled()) {
            return Optional.empty();
        }
        return WinTiersTagger.cache().get(uuid)
                .flatMap(tiers -> choose(tiers, config))
                .map(placement -> prefix(placement, config.showIcons()));
    }

    public static Optional<Placement> choose(PlayerTiers tiers, TaggerConfig config) {
        Map<String, Tier> shown = tiers.shown(config.showRetired());
        String mode = config.gameMode();
        if (!TaggerConfig.BEST_TIER.equals(mode)) {
            Tier tier = shown.get(mode);
            if (tier != null) {
                return Optional.of(new Placement(mode, tier));
            }
            if (!config.fallbackToBest()) {
                return Optional.empty();
            }
        }
        return best(shown);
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
            prefix.append(icon(placement.gameMode()));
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
