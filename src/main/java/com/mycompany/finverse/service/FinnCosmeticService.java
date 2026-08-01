package com.mycompany.finverse.service;

import com.mycompany.finverse.model.FinnClosetCatalog;
import com.mycompany.finverse.model.FinnClosetCatalog.Outfit;
import com.mycompany.finverse.model.FinnClosetCatalog.Tier;
import java.util.prefs.Preferences;

/**
 * Equip one complete Finn outfit at a time (no mixable slots).
 * Stickers buy the whole look; XP is never spent.
 */
public final class FinnCosmeticService {
    private static final Preferences PREFS = Preferences.userRoot().node("finverse/finn-closet");

    private FinnCosmeticService() {}

    public static Outfit equipped(String userId) {
        String id = PREFS.get(key(userId, "outfit"), FinnClosetCatalog.defaultOutfit().id());
        Outfit o = FinnClosetCatalog.byId(id);
        return o != null ? o : FinnClosetCatalog.defaultOutfit();
    }

    public static void equip(String userId, Outfit outfit) {
        if (userId == null || outfit == null) {
            return;
        }
        if (!isOwned(userId, outfit) && !isFreeDefault(outfit)) {
            return;
        }
        PREFS.put(key(userId, "outfit"), outfit.id());
    }

    public static boolean purchase(String userId, Outfit outfit, int playerLevel) {
        if (userId == null || outfit == null) {
            return false;
        }
        if (playerLevel < outfit.minLevel()) {
            return false;
        }
        if (isFreeDefault(outfit) || isOwned(userId, outfit)) {
            equip(userId, outfit);
            return true;
        }
        if (!StickerWallet.spend(userId, outfit.stickerCost())) {
            return false;
        }
        StickerWallet.grantOwned(userId, outfit.id());
        equip(userId, outfit);
        return true;
    }

    public static boolean canAfford(String userId, Outfit outfit, int playerLevel) {
        if (outfit == null) {
            return false;
        }
        if (playerLevel < outfit.minLevel()) {
            return false;
        }
        if (isFreeDefault(outfit) || isOwned(userId, outfit)) {
            return true;
        }
        return StickerWallet.balance(userId) >= outfit.stickerCost();
    }

    public static boolean isOwned(String userId, Outfit outfit) {
        return outfit != null && (isFreeDefault(outfit) || StickerWallet.owns(userId, outfit.id()));
    }

    public static boolean isFreeDefault(Outfit outfit) {
        return outfit != null && outfit.stickerCost() == 0 && outfit.tier() == Tier.BEGINNER
                && "default_copper".equals(outfit.id());
    }

    private static String key(String userId, String suffix) {
        return (userId != null ? userId : "anon") + "." + suffix;
    }
}
