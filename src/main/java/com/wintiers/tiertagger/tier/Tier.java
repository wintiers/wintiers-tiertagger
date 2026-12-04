package com.wintiers.tiertagger.tier;

import java.util.Locale;
import java.util.Optional;

public enum Tier {
    HT1(0xFFCC1A),
    LT1(0xE6B84A),
    HT2(0xC8CFDC),
    LT2(0xA3AAB8),
    HT3(0xE08A4C),
    LT3(0xC9822F),
    HT4(0x9CA3AF),
    LT4(0x7D8490),
    HT5(0x9CA3AF),
    LT5(0x7D8490);

    private final int color;

    Tier(int color) {
        this.color = color;
    }

    public int color() {
        return color;
    }

    public boolean isBetterThan(Tier other) {
        return ordinal() < other.ordinal();
    }

    public static Optional<Tier> parse(String value) {
        if (value == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(valueOf(value.toUpperCase(Locale.ROOT)));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
