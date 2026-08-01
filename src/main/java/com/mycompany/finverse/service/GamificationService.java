package com.mycompany.finverse.service;

import com.mycompany.finverse.dao.GamificationDao;
import com.mycompany.finverse.dao.UserDao;
import com.mycompany.finverse.model.LevelLadder;
import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.ui.PixelFinn;
import java.time.LocalDate;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GamificationService {
    private static final Logger log = LoggerFactory.getLogger(GamificationService.class);
    private final UserDao users = new UserDao();
    private final GamificationDao dao = new GamificationDao();

    public void awardXp(Trader t, int amount, String reason) {
        try {
            int old = t.getLevel();
            t.setXp(t.getXp() + amount);
            t.setLevel(LevelLadder.levelFromXp(t.getXp()));
            users.updateTraderProgress(t);
            dao.xp(t.getId(), amount, reason);
            if (t.getLevel() > old) {
                FinnCompanionService.flashProud();
                com.mycompany.finverse.audio.SoundManager.get()
                        .play(com.mycompany.finverse.audio.SoundManager.LEVEL_UP);
                String stage = FinnCompanionService.stageLabel(
                        FinnCompanionService.stageForLevel(t.getLevel()));
                SwingUtilities.invokeLater(() -> {
                    ImageIcon icon = PixelFinn.toIcon(
                            FinnCompanionService.stageForLevel(t.getLevel()),
                            FinnCompanionService.Mood.PROUD, 64);
                    JLabel msg = new JLabel("<html><b>Level up!</b><br/>"
                            + t.getRankTitle() + "<br/><i>" + stage + " evolved!</i></html>");
                    JOptionPane.showMessageDialog(null, msg, "Finn leveled up",
                            JOptionPane.INFORMATION_MESSAGE, icon);
                });
            }
        } catch (Exception e) {
            log.warn("XP award failed", e);
        }
    }

    public void checkin(Trader t) {
        LocalDate d = LocalDate.now();
        if (d.equals(t.getLastCheckinDate())) {
            return;
        }
        t.setCheckinStreak(d.minusDays(1).equals(t.getLastCheckinDate())
                ? t.getCheckinStreak() + 1 : 1);
        t.setLastCheckinDate(d);
        try {
            users.updateTraderProgress(t);
        } catch (Exception e) {
            log.warn("Check-in save failed", e);
        }
        awardXp(t, 5, "Daily check-in"); // match brief: +5 for check-in
    }

    public GamificationDao dao() {
        return dao;
    }
}
