package com.wintiers.tiertagger.api;

import com.wintiers.tiertagger.tier.Tier;

import java.util.Map;
import java.util.UUID;

public record PlayerProfile(
        UUID uuid,
        String name,
        String region,
        int points,
        String title,
        Integer position,
        int rankedPlayers,
        Map<String, Tier> tiers,
        Map<String, Tier> peakTiers
) {
}
