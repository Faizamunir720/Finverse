package com.mycompany.finverse.model;

/**
 * Story campaign chapters wrapping existing quest conditions.
 * Same logic, narrative arc with Finn as guide.
 */
public final class StoryChapters {
    public record Chapter(int number, String code, String title, String blurb, String questCondition) {}

    public static final Chapter[] ALL = {
            new Chapter(1, "CH1_VAULT", "Open Your Vault",
                    "Finn found an empty vault. Make your first deposit and wake the coins.",
                    "FIRST_DEPOSIT"),
            new Chapter(2, "CH2_TRADE", "First Trade",
                    "A coin alone is lonely. Buy your first shares and meet the market.",
                    "FIRST_TRADE"),
            new Chapter(3, "CH3_JARS", "Don't Put All Your Coins in One Jar",
                    "Finn juggles jars best when none is too heavy. Diversify (no holding above 30%).",
                    "MAX_HOLDING_30"),
            new Chapter(4, "CH4_STORM", "Weathering the Storm",
                    "Hold through a simulated dip — Steady Hands energy.",
                    "STEADY_HANDS"),
            new Chapter(5, "CH5_NET", "The Safety Net",
                    "Place your first stop-loss. Finn sleeps better with a net under the tightrope.",
                    "FIRST_STOP_LOSS"),
            new Chapter(6, "CH6_LIMITS", "Patience Pays",
                    "Use a limit order and a stop-loss in the same week — plan, don't chase.",
                    "LIMIT_AND_STOP_WEEK"),
    };

    private StoryChapters() {}
}
