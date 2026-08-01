package com.mycompany.finverse.model;

/**
 * Named cast for checkpoint vaults + side-quest guardians.
 * Personality drives quiz reaction lines (not just random sprites on the path).
 */
public final class GuardianRoster {
    public enum Role { CHECKPOINT, SIDE_QUEST, LESSON_HOST }
    public enum Voice { WARM, TERSE, LOUD, DRY, CALM }

    public record Guardian(
            String id,
            String name,
            String oneLiner,
            Voice voice,
            Role role,
            int pixelBuddyUnitId, // reuse existing PixelBuddy art
            int sectionId // 1–5 for checkpoint; 0 for side-quest
    ) {}

    /** One checkpoint host per section. */
    public static final Guardian[] CHECKPOINTS = {
            new Guardian("cp_rookie", "Ms. Jar",
                    "Cheers every first vault open like opening night.",
                    Voice.WARM, Role.CHECKPOINT, 1, 1),
            new Guardian("cp_explorer", "Coach Slice",
                    "Ownership first. If you can't explain the slice, you don't buy.",
                    Voice.TERSE, Role.CHECKPOINT, 2, 2),
            new Guardian("cp_trader", "Captain First-Buy",
                    "Brave small buys beat freezing forever.",
                    Voice.LOUD, Role.CHECKPOINT, 4, 3),
            new Guardian("cp_strategist", "Planner Pip",
                    "Write the rule while calm — Future You will thank you.",
                    Voice.DRY, Role.CHECKPOINT, 9, 4),
            new Guardian("cp_pm", "Sage Room",
                    "Measures the ride, not just the finish line.",
                    Voice.CALM, Role.CHECKPOINT, 12, 5)
    };

    /** Side-quest guardians who stand beside the path. */
    public static final Guardian[] SIDE_QUESTS = {
            new Guardian("sq_weather", "Weather Kid",
                    "Reads price like sailors read wind — panic optional.",
                    Voice.CALM, Role.SIDE_QUEST, 5, 0),
            new Guardian("sq_spread", "Coach Spread",
                    "Lost a vault to one jar once. Won't let you.",
                    Voice.TERSE, Role.SIDE_QUEST, 6, 0),
            new Guardian("sq_line", "Ms. Line",
                    "Draws charts like storyboards — hates one-page judgments.",
                    Voice.DRY, Role.SIDE_QUEST, 7, 0),
            new Guardian("sq_echo", "Scout Echo",
                    "Watches without spending. Curiosity is free.",
                    Voice.WARM, Role.SIDE_QUEST, 10, 0),
            new Guardian("sq_theo", "Ticket Theo",
                    "Options are samples — tiny tickets, big lessons.",
                    Voice.LOUD, Role.SIDE_QUEST, 11, 0)
    };

    public static Guardian checkpointForSection(int sectionId) {
        for (Guardian g : CHECKPOINTS) {
            if (g.sectionId() == sectionId) {
                return g;
            }
        }
        return CHECKPOINTS[0];
    }

    public static String reactCorrect(Guardian g, String base) {
        if (g == null) {
            return base;
        }
        return switch (g.voice()) {
            case WARM -> "Yes! " + (base != null ? base : "You've got this.");
            case TERSE -> base != null ? base.replace('!', '.') : "Correct.";
            case LOUD -> (base != null ? base : "Nailed it") + "!!";
            case DRY -> "Mm. " + (base != null ? base : "That tracks.");
            case CALM -> "Easy… " + (base != null ? base : "steady.");
        };
    }

    public static String reactWrong(Guardian g, String teach) {
        String t = teach != null && !teach.isBlank() ? teach : "try another angle.";
        if (g == null) {
            return "Not quite — " + t;
        }
        return switch (g.voice()) {
            case WARM -> "Almost — " + t + " I'm still with you.";
            case TERSE -> "No. " + t;
            case LOUD -> "Whoa, miss! " + t;
            case DRY -> "Not that. " + t;
            case CALM -> "Pause… " + t;
        };
    }

    private GuardianRoster() {}
}
