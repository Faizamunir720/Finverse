package com.mycompany.finverse.service;

import com.mycompany.finverse.dao.UserDao;
import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.model.VaultTrail;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Persist Vault Trail progress + onboarding prefs. */
public class LearnProgressService {
    private static final Logger log = LoggerFactory.getLogger(LearnProgressService.class);
    private final UserDao users = new UserDao();
    private final GamificationService xp = new GamificationService();

    public void saveOnboarding(Trader t, String goal, String fear, int dailyMin) {
        t.setLearnGoal(goal);
        t.setLearnFear(fear);
        t.setDailyGoalMin(dailyMin);
        t.setOnboardingDone(true);
        persist(t);
        FinnCompanionService.flashProud();
        xp.awardXp(t, 10, "Met Finn");
    }

    public void completeUnit(Trader t, VaultTrail.Unit unit) {
        if (unit == null) return;
        if (t.getLearnerUnit() >= unit.id()) {
            return; // already done
        }
        if (unit.id() != t.getLearnerUnit() + 1) {
            return; // must go in order
        }
        t.setLearnerUnit(unit.id());
        persist(t);
        xp.awardXp(t, unit.xpReward(), "Vault: " + unit.title());
        FinnCompanionService.flashProud();
    }

    public void persist(Trader t) {
        try {
            users.updateTraderProgress(t);
        } catch (Exception e) {
            log.warn("Learn progress save failed", e);
        }
    }
}
