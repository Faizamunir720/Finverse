package com.mycompany.finverse.service;

import java.util.prefs.Preferences;

/**
 * Spendable sticker currency — separate from XP (never spend XP).
 * Persist in Preferences (same pattern as coin skins); no trading/wallet DB changes.
 */
public final class StickerWallet {
    private static final Preferences PREFS = Preferences.userRoot().node("finverse/stickers");

    private StickerWallet() {}

    public static int balance(String userId) {
        return PREFS.getInt(key(userId, "balance"), 0);
    }

    public static void award(String userId, int amount, String reason) {
        if (userId == null || amount <= 0) {
            return;
        }
        int next = balance(userId) + amount;
        PREFS.putInt(key(userId, "balance"), next);
        PREFS.put(key(userId, "lastReason"), reason != null ? reason : "");
    }

    /** Spend stickers; returns false if not enough. */
    public static boolean spend(String userId, int amount) {
        if (userId == null || amount <= 0) {
            return false;
        }
        int bal = balance(userId);
        if (bal < amount) {
            return false;
        }
        PREFS.putInt(key(userId, "balance"), bal - amount);
        return true;
    }

    public static boolean owns(String userId, String itemId) {
        return PREFS.getBoolean(key(userId, "own." + itemId), false);
    }

    public static void grantOwned(String userId, String itemId) {
        if (userId == null || itemId == null) {
            return;
        }
        PREFS.putBoolean(key(userId, "own." + itemId), true);
    }

    private static String key(String userId, String suffix) {
        return (userId != null ? userId : "anon") + "." + suffix;
    }
}
