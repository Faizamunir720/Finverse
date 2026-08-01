package com.mycompany.finverse.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Section → Unit → Level hierarchy over the existing VaultTrail units.
 * Research anchors: Duolingo path (section/unit/lesson), Investopedia/Coursera
 * module order (cash → ownership → market → risk → portfolio).
 * <p>
 * Feature gates still key off {@link Trader#getLearnerUnit()} (highest completed unit).
 */
public final class VaultCurriculum {
    public enum NodeKind { LEVEL, CHECKPOINT, SIDE_QUEST }

    public record Section(int id, String name, String blurb, int firstUnitId, int lastUnitId) {}

    /**
     * A playable trail node. Regular levels are icon-only; checkpoints/side-quests
     * carry a guardian id for full-size character art.
     */
    public record TrailNode(
            NodeKind kind,
            String id,
            String label,
            int unitId,           // VaultTrail unit to open (0 = none)
            int sectionId,
            String guardianId,    // null for regular levels
            boolean stickerChance // side-quests can drop stickers
    ) {}

    public static final List<Section> SECTIONS = List.of(
            new Section(1, "Rookie",
                    "Cash, ownership, and what a market even is.", 1, 3),
            new Section(2, "Explorer",
                    "Your first share, ups & downs, spreading risk.", 4, 6),
            new Section(3, "Trader",
                    "Charts, weather (volatility), and calm plans.", 7, 9),
            new Section(4, "Strategist",
                    "Watchlists and options as practice tickets.", 10, 11),
            new Section(5, "Portfolio Manager",
                    "Concentration, risk-adjusted thinking, the big room.", 12, 12)
    );

    /** Flattened trail for the map — levels (per unit) + checkpoint after each section + side quests. */
    public static List<TrailNode> trailNodes() {
        List<TrailNode> nodes = new ArrayList<>();
        int sideQi = 0;
        for (Section sec : SECTIONS) {
            for (int u = sec.firstUnitId(); u <= sec.lastUnitId(); u++) {
                VaultTrail.Unit unit = VaultTrail.UNITS.get(u - 1);
                // 3 short "levels" per unit (concept → check → action/wrap) as numbered icons
                nodes.add(new TrailNode(NodeKind.LEVEL, "L" + u + "a", "L" + u + ".1",
                        u, sec.id(), null, false));
                nodes.add(new TrailNode(NodeKind.LEVEL, "L" + u + "b", "L" + u + ".2",
                        u, sec.id(), null, false));
                nodes.add(new TrailNode(NodeKind.LEVEL, "L" + u + "c", unit.title(),
                        u, sec.id(), null, false));
                // side-quest between units occasionally
                if (u == sec.firstUnitId() + 1 && sideQi < GuardianRoster.SIDE_QUESTS.length) {
                    GuardianRoster.Guardian g = GuardianRoster.SIDE_QUESTS[sideQi++];
                    nodes.add(new TrailNode(NodeKind.SIDE_QUEST, g.id(), g.name(),
                            u, sec.id(), g.id(), true));
                }
            }
            GuardianRoster.Guardian cp = GuardianRoster.checkpointForSection(sec.id());
            nodes.add(new TrailNode(NodeKind.CHECKPOINT, cp.id(), sec.name() + " Vault",
                    sec.lastUnitId(), sec.id(), cp.id(), false));
        }
        return List.copyOf(nodes);
    }

    public static Section sectionForUnit(int unitId) {
        for (Section s : SECTIONS) {
            if (unitId >= s.firstUnitId() && unitId <= s.lastUnitId()) {
                return s;
            }
        }
        return SECTIONS.get(0);
    }

    public static boolean sectionUnlocked(Trader t, Section s) {
        if (s.id() <= 1) {
            return true;
        }
        Section prev = SECTIONS.get(s.id() - 2);
        return t.getLearnerUnit() >= prev.lastUnitId();
    }

    private VaultCurriculum() {}
}
