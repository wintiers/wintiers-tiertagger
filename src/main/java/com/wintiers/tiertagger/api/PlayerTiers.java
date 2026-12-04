package com.wintiers.tiertagger.api;

import com.wintiers.tiertagger.tier.Tier;

import java.util.Map;

public record PlayerTiers(String name, String region, Map<String, Tier> tiers) {
}
