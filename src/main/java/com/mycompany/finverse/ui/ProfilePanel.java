package com.mycompany.finverse.ui;

import com.mycompany.finverse.audio.SoundManager;
import com.mycompany.finverse.dao.GamificationDao;
import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.service.FinnCompanionService;
import com.mycompany.finverse.service.GamificationService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;

public class ProfilePanel extends JPanel {
    private Trader trader;
    private final GamificationService gamification = new GamificationService();
    private final GamificationDao dao = new GamificationDao();
    private final JLabel level = new JLabel();
    private final JLabel streak = new JLabel();
    private final JLabel badges = new JLabel();
    private final JLabel finnStage = new JLabel();
    private final SegmentedBar xp = new SegmentedBar();
    private final JTextArea tips = new JTextArea();
    private final JCheckBox muteBox = new JCheckBox("Mute sounds");
    private final JSlider volumeSlider = new JSlider(0, 100, 70);
    private final JLabel volumeLabel = new JLabel();

    public ProfilePanel(Trader trader) {
        this.trader = trader;
        setLayout(new BorderLayout(12, 12));
        setOpaque(false);
        UiTheme.pad(this);

        JPanel top = new JPanel(new GridLayout(0, 1, 4, 4));
        top.setOpaque(false);
        level.setFont(FinverseTheme.pressStart(13));
        level.setForeground(FinverseTheme.TEXT_PRIMARY);
        finnStage.setFont(FinverseTheme.vt(18));
        finnStage.setForeground(FinverseTheme.BRAND_POP);
        streak.setFont(FinverseTheme.vt(18));
        badges.setFont(FinverseTheme.vt(18));
        top.add(level);
        top.add(finnStage);
        top.add(xp);
        top.add(streak);
        top.add(badges);

        // Settings — sound (prefs-backed)
        SoundManager sm = SoundManager.get();
        muteBox.setOpaque(false);
        muteBox.setFont(FinverseTheme.vt(18));
        muteBox.setForeground(FinverseTheme.TEXT_PRIMARY);
        muteBox.setSelected(sm.isMuted());
        muteBox.addActionListener(e -> {
            sm.setMuted(muteBox.isSelected());
            if (!sm.isMuted()) {
                sm.play(SoundManager.UI_CLICK);
            }
            syncVolumeEnabled();
        });
        volumeSlider.setOpaque(false);
        volumeSlider.setValue(Math.round(sm.getVolume() * 100));
        volumeSlider.setMajorTickSpacing(25);
        volumeSlider.setPaintTicks(true);
        volumeSlider.addChangeListener(e -> {
            sm.setVolume(volumeSlider.getValue() / 100f);
            volumeLabel.setText("Volume " + volumeSlider.getValue() + "%");
        });
        volumeLabel.setFont(FinverseTheme.vt(16));
        volumeLabel.setForeground(FinverseTheme.TEXT_SECONDARY);
        volumeLabel.setText("Volume " + volumeSlider.getValue() + "%");
        syncVolumeEnabled();

        JPanel soundRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        soundRow.setOpaque(false);
        soundRow.setBorder(new EmptyBorder(8, 0, 4, 0));
        JLabel settingsTitle = new JLabel("SETTINGS");
        settingsTitle.setFont(FinverseTheme.pressStart(10));
        settingsTitle.setForeground(FinverseTheme.TEXT_SECONDARY);
        soundRow.add(settingsTitle);
        soundRow.add(muteBox);
        soundRow.add(volumeLabel);
        soundRow.add(volumeSlider);

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(top, BorderLayout.CENTER);
        north.add(soundRow, BorderLayout.SOUTH);

        tips.setEditable(false);
        tips.setOpaque(false);
        tips.setFont(FinverseTheme.vt(19));
        tips.setForeground(FinverseTheme.TEXT_PRIMARY);

        add(north, BorderLayout.NORTH);
        add(new PanelChrome(new JScrollPane(tips)), BorderLayout.CENTER);
        refresh();
    }

    private void syncVolumeEnabled() {
        boolean on = !muteBox.isSelected();
        volumeSlider.setEnabled(on);
        volumeLabel.setEnabled(on);
    }

    public void setTrader(Trader t) {
        trader = t;
        refresh();
    }

    public final void refresh() {
        gamification.checkin(trader);
        level.setText("LEVEL " + trader.getLevel() + " · " + trader.getRankTitle());
        xp.setMaximum(Math.max(100, (trader.getLevel() + 1) * 100));
        xp.setValue(trader.getXp());
        streak.setText("★ DAILY STREAK: " + trader.getCheckinStreak());
        var stage = FinnCompanionService.stageForLevel(trader.getLevel());
        finnStage.setText("Finn stage: " + FinnCompanionService.stageLabel(stage));
        SoundManager sm = SoundManager.get();
        muteBox.setSelected(sm.isMuted());
        volumeSlider.setValue(Math.round(sm.getVolume() * 100));
        syncVolumeEnabled();
        try {
            badges.setText("● STICKERS: " + dao.badgeCount(trader.getId())
                    + "  (open Stickers nav to see the album)");
            tips.setText(
                    "Vault Trail first — then the Gym\n\n"
                            + "• Play = sticker-window chapters with Finn (your main path)\n"
                            + "• Wallet / Trade Gym unlock as you clear units\n"
                            + "• Pink underlined words = tap for plain English\n"
                            + "• Stickers = album rewards; Story = longer campaign lore\n"
                            + "• Finn's face = portfolio health, not a profit scoreboard\n"
                            + "• Profile Settings = mute / volume for soft UI sounds\n\n"
                            + "Goal: " + trader.getLearnGoal()
                            + "  · Fear focus: " + trader.getLearnFear()
                            + "  · Daily: " + trader.getDailyGoalMin() + " min\n"
                            + "XP from discipline only — never from P&L luck.");
        } catch (Exception e) {
            tips.setText("Profile status unavailable.");
        }
    }
}
