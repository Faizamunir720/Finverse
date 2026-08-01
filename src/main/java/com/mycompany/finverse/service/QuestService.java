package com.mycompany.finverse.service;

import com.mycompany.finverse.dao.GamificationDao;
import com.mycompany.finverse.model.Quest;
import com.mycompany.finverse.model.Trader;

/**
 * One-time quest milestones — never re-award XP on every trade.
 */
public class QuestService {
    private final GamificationDao dao = new GamificationDao();
    private final GamificationService xp = new GamificationService();

    public void seed() {
        try {
            for (String[] q : new String[][]{
                    {"FIRST_BUY", "First Position", "Buy a stock", "25", "BUY"},
                    {"FIVE_HOLDINGS", "Diversify", "Hold five stocks", "75", "DIVERSIFY"},
                    {"CHECKIN_3", "Habit Builder", "Check in three days", "50", "CHECKIN"}
            }) {
                Quest x = new Quest();
                x.setCode(q[0]);
                x.setTitle(q[1]);
                x.setDescription(q[2]);
                x.setXpReward(Integer.parseInt(q[3]));
                x.setConditionType(q[4]);
                dao.quest(x);
            }
        } catch (Exception ignored) {
        }
    }

    public void checkQuestCompletion(Trader t, String condition, int holdings) {
        if (t == null || condition == null) {
            return;
        }
        try {
            for (Quest q : dao.quests()) {
                if (!condition.equals(q.getConditionType())) {
                    continue;
                }
                if ("DIVERSIFY".equals(condition) && holdings < 5) {
                    continue;
                }
                // Already complete → never re-award
                if (dao.questComplete(t.getId(), q.getId())) {
                    continue;
                }
                if (dao.completeQuest(t.getId(), q.getId())) {
                    // Guard against MERGE always returning >0 on update: only XP if reason fresh
                    String reason = "Quest: " + q.getTitle();
                    if (!dao.hasXpReason(t.getId(), reason)) {
                        xp.awardXp(t, q.getXpReward(), reason);
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }
}
