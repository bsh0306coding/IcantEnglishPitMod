package com.mypit.core;

import java.util.Locale;
import java.util.regex.Pattern;

/** 거래에서 값으로 주고받는 물건. */
public enum TradeItem {
    VILE("vile", "바일", "Chunk of Vile"),
    PANTS("pants", "프레시 바지", null),
    CACTUS("cactus", "선인장", "Philosopher's Cactus"),
    FEATHER("feather", "깃털", "Funky Feather"),
    GEM("gem", "보석", "Totally Legit Gem");

    private static final Pattern FRESH_PANTS = Pattern.compile("Fresh (Red|Orange|Yellow|Green|Blue) Pants");

    public final String key;
    public final String korean;
    private final String exactName;

    TradeItem(String key, String korean, String exactName) {
        this.key = key;
        this.korean = korean;
        this.exactName = exactName;
    }

    public static TradeItem fromItemName(String displayName) {
        String name = PitChat.stripColors(displayName).trim();
        for (TradeItem item : values()) {
            if (item.exactName != null && item.exactName.equals(name)) return item;
        }
        return FRESH_PANTS.matcher(name).matches() ? PANTS : null;
    }

    public static TradeItem fromKey(String key) {
        if (key == null) return null;
        String k = key.toLowerCase(Locale.ROOT);
        for (TradeItem item : values()) {
            if (item.key.equals(k) || item.korean.replace(" ", "").equals(k)) return item;
        }
        return null;
    }
}
