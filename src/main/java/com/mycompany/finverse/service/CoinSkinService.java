package com.mycompany.finverse.service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.prefs.Preferences;

/**
 * Cosmetic coin skins for the wallet jar — unlocked by stickers, no gameplay effect.
 * Persisted via Java Preferences (no DB schema change).
 */
public final class CoinSkinService {
    public enum Skin { CLASSIC, STRIPED, STARRED, MINT }

    private static final Preferences PREFS = Preferences.userRoot().node("finverse/coin-skin");

    private CoinSkinService() {}

    public static Map<Skin, String> catalog() {
        Map<Skin, String> m = new LinkedHashMap<>();
        m.put(Skin.CLASSIC, "Classic butter coin (starter)");
        m.put(Skin.STRIPED, "Striped coin — First Trade sticker");
        m.put(Skin.STARRED, "Starred coin — Diversified sticker");
        m.put(Skin.MINT, "Mint coin — Steady Hands sticker");
        return m;
    }

    public static String icon(Skin s) {
        return "coin_" + s.name().toLowerCase() + ".png";
    }

    public static boolean unlocked(long userId, Skin skin, java.util.Set<String> badgeCodes) {
        return switch (skin) {
            case CLASSIC -> true;
            case STRIPED -> badgeCodes.contains("FIRST_TRADE");
            case STARRED -> badgeCodes.contains("DIVERSIFIED");
            case MINT -> badgeCodes.contains("STEADY_HANDS");
        };
    }

    public static Skin selected(long userId) {
        String v = PREFS.get("user-" + userId, Skin.CLASSIC.name());
        try {
            return Skin.valueOf(v);
        } catch (Exception e) {
            return Skin.CLASSIC;
        }
    }

    public static void select(long userId, Skin skin) {
        PREFS.put("user-" + userId, skin.name());
    }
}
