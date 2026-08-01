package com.mycompany.finverse.model;

public final class LevelLadder {
    private static final String[] NAMES = {
            "Intern", "Analyst", "Associate", "Trader", "Senior Trader",
            "Strategist", "Portfolio Manager", "Fund Manager", "Market Wizard", "Legend"
    };

    private LevelLadder() {}

    public static String nameForLevel(int level) {
        if (level < 1) level = 1;
        if (level >= NAMES.length) return NAMES[NAMES.length - 1];
        return NAMES[level - 1];
    }

    /** level = max(1, floor((xp/100)^(1/1.5))) */
    public static int levelFromXp(int xp) {
        if (xp <= 0) return 1;
        double raw = Math.pow(xp / 100.0, 1.0 / 1.5);
        int level = (int) Math.floor(raw);
        return Math.max(1, level);
    }
}
