package com.wintiers.tiertagger.tier;

import com.wintiers.tiertagger.WinTiersTagger;
import com.wintiers.tiertagger.api.GameMode;
import com.wintiers.tiertagger.api.WinTiersApi;
import com.wintiers.tiertagger.config.TaggerConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class GameModes {
    private static final List<GameMode> DEFAULTS = List.of(
            new GameMode("vanilla", "Crystal"),
            new GameMode("uhc", "UHC"),
            new GameMode("pot", "Pot"),
            new GameMode("nethop", "NethOP"),
            new GameMode("smp", "DiaSMP"),
            new GameMode("sword", "Sword"),
            new GameMode("axe", "Axe"),
            new GameMode("mace", "Mace"),
            new GameMode("spearmace", "Spear Mace"),
            new GameMode("cart", "Cart"));

    private static volatile List<GameMode> modes = DEFAULTS;

    private GameModes() {
    }

    public static void refresh(WinTiersApi api) {
        api.gameModes().whenComplete((loaded, error) -> {
            if (error != null) {
                WinTiersTagger.LOGGER.warn("Could not load gamemodes, using the built-in list", error);
            } else if (!loaded.isEmpty()) {
                modes = List.copyOf(loaded);
            }
        });
    }

    public static List<GameMode> all() {
        return modes;
    }

    public static Optional<GameMode> find(String id) {
        return modes.stream().filter(mode -> mode.id().equals(id)).findFirst();
    }

    public static List<String> selectable() {
        List<String> ids = new ArrayList<>();
        ids.add(TaggerConfig.BEST_TIER);
        modes.forEach(mode -> ids.add(mode.id()));
        return ids;
    }

    public static String next(String current) {
        List<String> ids = selectable();
        int index = ids.indexOf(current);
        return ids.get((index + 1) % ids.size());
    }
}
