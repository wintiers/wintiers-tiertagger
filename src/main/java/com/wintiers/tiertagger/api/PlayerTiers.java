package com.wintiers.tiertagger.api;

import com.wintiers.tiertagger.tier.Tier;

import java.util.HashMap;
import java.util.Map;

public record PlayerTiers(String name, String region, Map<String, Tier> tiers, Map<String, Tier> peakTiers) {
    /** The tiers to show: with {@code retired}, each gamemode's peak tier where the player has one, else the current tier. */
    public Map<String, Tier> shown(boolean retired) {
        if (!retired || peakTiers.isEmpty()) {
            return tiers;
        }
        Map<String, Tier> shown = new HashMap<>(tiers);
        shown.putAll(peakTiers);
        return shown;
    }
}
