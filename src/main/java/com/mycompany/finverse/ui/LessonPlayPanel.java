package com.mycompany.finverse.ui;

import com.mycompany.finverse.audio.SoundManager;
import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.model.VaultTrail;
import com.mycompany.finverse.model.VaultTrail.Step;
import com.mycompany.finverse.model.VaultTrail.Unit;
import com.mycompany.finverse.service.GamificationService;
import com.mycompany.finverse.service.LearnProgressService;
import com.mycompany.finverse.service.StickerWallet;
import com.mycompany.finverse.service.TradingService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/**
 * Interactive Vault unit player — themed lesson scene + soft sound feedback.
 * Financial logic unchanged; polish only.
 */
public class LessonPlayPanel extends JPanel {
    private static final int QUIZ_XP = 4;

    private Trader trader;
    private final Consumer<VaultTrail.Unit> onUnitComplete;
    private final Runnable onBalanceChanged;
    private final LearnProgressService learn = new LearnProgressService();
    private final TradingService trading = new TradingService();
    private final GamificationService xp = new GamificationService();
    private final VaultCrewHostPanel host = new VaultCrewHostPanel();
    private final LessonSceneCard scene = new LessonSceneCard();

    private Unit unit;
    private int stepIndex;
    private int correctStreak;
    private final JLabel feedback = new JLabel(" ");
    private final JPanel choices = new JPanel(new GridLayout(0, 1, 6, 6));
    private final JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private final JPanel jargonRow = new JPanel(new FlowLayout(FlowLayout.LEFT));

    public LessonPlayPanel(Trader trader, Consumer<VaultTrail.Unit> onUnitComplete,
                           Runnable onBalanceChanged) {
        this.trader = trader;
        this.onUnitComplete = onUnitComplete;
        this.onBalanceChanged = onBalanceChanged;
        setLayout(new BorderLayout(20, 12));
        setOpaque(false);
        setBorder(new EmptyBorder(20, 24, 20, 16));

        feedback.setFont(FinverseTheme.vt(17));
        feedback.setOpaque(true);
        feedback.setBackground(FinverseTheme.BG_PANEL);
        feedback.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FinverseTheme.TEXT_PRIMARY, 2),
                new EmptyBorder(8, 12, 8, 12)));
        feedback.setVisible(false);

        choices.setOpaque(false);
        choices.setBorder(new EmptyBorder(12, 0, 8, 0));
        actionRow.setOpaque(false);
        jargonRow.setOpaque(false);

        JButton quit = new JButton("✕");
        quit.setFont(FinverseTheme.pressStart(12));
        quit.setForeground(FinverseTheme.TEXT_PRIMARY);
        quit.setBackground(FinverseTheme.ACCENT_LOSS);
        quit.setFocusPainted(false);
        quit.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FinverseTheme.TEXT_PRIMARY, 2),
                new EmptyBorder(6, 12, 6, 12)));
        quit.setToolTipText("Quit lesson — back to Vault Trail");
        quit.addActionListener(e -> {
            SoundManager.get().play(SoundManager.UI_CLICK);
            quitLesson();
        });

        JLabel quitHint = new JLabel("Quit");
        quitHint.setFont(FinverseTheme.vt(14));
        quitHint.setForeground(FinverseTheme.TEXT_SECONDARY);

        JPanel quitWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        quitWrap.setOpaque(false);
        quitWrap.add(quitHint);
        quitWrap.add(quit);
        scene.northSlot().add(quitWrap, BorderLayout.EAST);

        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.setOpaque(false);
        south.add(jargonRow, BorderLayout.NORTH);
        south.add(feedback, BorderLayout.CENTER);
        JPanel answers = new JPanel(new BorderLayout(0, 8));
        answers.setOpaque(false);
        answers.add(choices, BorderLayout.CENTER);
        answers.add(actionRow, BorderLayout.SOUTH);
        south.add(answers, BorderLayout.SOUTH);
        scene.southSlot().add(south, BorderLayout.CENTER);

        // Point at text when each concept sentence appears
        scene.setOnSentenceReveal(host::gesturePoint);

        host.setPreferredSize(new Dimension(320, 0));
        add(new PanelChrome(scene), BorderLayout.CENTER);
        add(host, BorderLayout.EAST);
    }

    private void quitLesson() {
        if (onUnitComplete != null) {
            onUnitComplete.accept(null);
        }
    }

    public void setTrader(Trader t) {
        this.trader = t;
    }

    public void startNext() {
        startUnit(VaultTrail.nextFor(trader));
    }

    public void startUnit(Unit chosen) {
        unit = chosen;
        correctStreak = 0;
        if (unit == null) {
            host.say("No more windows right now — hit Stickers or the Gym.");
            scene.revealPrompt("Trail clear for this season of windows.");
            feedback.setVisible(false);
            choices.removeAll();
            actionRow.removeAll();
            JButton back = PixelButton.primaryButton("Back to Vault Trail");
            back.addActionListener(e -> {
                if (onUnitComplete != null) onUnitComplete.accept(null);
            });
            actionRow.add(back);
            revalidate();
            return;
        }
        scene.setUnitProp(unit.id());
        host.bindUnit(unit.id());
        stepIndex = 0;
        showStep();
        if (PixelBuddy.cameoUnitId(unit.id()) != null) {
            TimerDelay.run(700, host::flashCameo);
        }
    }

    private void showStep() {
        if (stepIndex >= unit.steps().size()) {
            finishUnit();
            return;
        }
        Step s = unit.steps().get(stepIndex);
        scene.progressLabel().setText("UNIT " + unit.id() + " · " + unit.title()
                + " · step " + (stepIndex + 1) + "/" + unit.steps().size()
                + (correctStreak > 0 ? " · streak " + correctStreak : ""));
        feedback.setVisible(false);
        String line = s.finnLine() != null ? s.finnLine() : "You got this.";
        host.say(line);
        // Progressive text reveal (triggers point gesture per sentence)
        String promptText = s.prompt();
        if (s.stickerBonus()) {
            promptText = "★ STICKER BONUS — get this right for a Closet sticker (no XP on this one)\n\n"
                    + promptText;
        }
        scene.revealPrompt(promptText);
        if (s.type() == VaultTrail.StepType.COMIC || s.jargonKey() != null) {
            host.gesturePoint();
        }

        choices.removeAll();
        actionRow.removeAll();
        jargonRow.removeAll();
        if (s.jargonKey() != null) {
            jargonRow.add(new JLabel("Tap: "));
            jargonRow.add(new JargonChip(s.jargonKey(), s.jargonKey()));
        }

        switch (s.type()) {
            case COMIC -> {
                JButton next = PixelButton.primaryButton("Next");
                next.addActionListener(e -> {
                    SoundManager.get().play(SoundManager.LESSON_STEP);
                    stepIndex++;
                    showStep();
                });
                actionRow.add(next);
            }
            case QUIZ -> {
                String[] opts = s.choices();
                for (int i = 0; i < opts.length; i++) {
                    final int idx = i;
                    JButton b = PixelButton.goldButton(opts[i]);
                    b.addActionListener(e -> answer(idx, s, b));
                    choices.add(b);
                }
            }
            case ACTION_DEPOSIT -> {
                JButton dep = PixelButton.gainButton("Deposit $500 practice coins");
                dep.addActionListener(e -> doDeposit());
                actionRow.add(dep);
            }
            case ACTION_BUY -> {
                JButton buy = PixelButton.gainButton("Buy 2 FINN shares");
                buy.addActionListener(e -> doBuy());
                actionRow.add(buy);
            }
            default -> {
                stepIndex++;
                showStep();
            }
        }
        revalidate();
        repaint();
    }

    private void answer(int idx, Step s, JButton clicked) {
        if (idx == s.correctIndex()) {
            correctStreak++;
            if (s.stickerBonus()) {
                SoundManager.get().play(SoundManager.BADGE_UNLOCK);
                StickerWallet.award(String.valueOf(trader.getId()), 1, "Bonus ★: " + unit.title());
                String reward = "★ Sticker earned! Closet balance +1";
                if (correctStreak >= 3) {
                    reward += " · streak " + correctStreak + "!";
                }
                showFeedback(true, reward + " — " + (s.teachNote() != null ? s.teachNote() : s.finnLine()));
                host.reactRight("Sticker get! " + (s.finnLine() != null ? s.finnLine() : ""));
            } else {
                SoundManager.get().play(SoundManager.QUIZ_CORRECT);
                String reward = "Nice! +" + QUIZ_XP + " XP";
                if (correctStreak >= 3) {
                    reward += " · streak " + correctStreak + "!";
                }
                showFeedback(true, reward + " — " + (s.teachNote() != null ? s.teachNote() : s.finnLine()));
                host.reactRight("Yes! " + (s.finnLine() != null ? s.finnLine() : ""));
                try {
                    xp.awardXp(trader, QUIZ_XP, "Quiz hit: " + unit.title());
                    if (onBalanceChanged != null) {
                        onBalanceChanged.run();
                    }
                } catch (Exception ignored) {
                }
            }
            clicked.setBackground(FinverseTheme.ACCENT_GAIN);
            for (java.awt.Component c : choices.getComponents()) {
                c.setEnabled(false);
            }
            stepIndex++;
            TimerDelay.run(900, this::showStep);
        } else {
            correctStreak = 0;
            SoundManager.get().play(SoundManager.QUIZ_WRONG);
            String teach = s.teachNote() != null ? s.teachNote()
                    : ("Think again — " + (s.finnLine() != null ? s.finnLine() : "try another option."));
            showFeedback(false, "Wrong attempt — " + teach);
            host.reactWrong(teach);
            clicked.setBackground(FinverseTheme.ACCENT_LOSS);
            for (java.awt.Component c : choices.getComponents()) {
                c.setEnabled(false);
            }
            TimerDelay.run(700, () -> {
                clicked.setBackground(FinverseTheme.ACCENT_GOLD);
                for (java.awt.Component c : choices.getComponents()) {
                    c.setEnabled(true);
                }
            });
        }
    }

    private void showFeedback(boolean ok, String text) {
        feedback.setVisible(true);
        feedback.setText("<html>" + text + "</html>");
        feedback.setBackground(ok ? new Color(232, 255, 242) : new Color(255, 236, 232));
        feedback.setForeground(FinverseTheme.TEXT_PRIMARY);
        feedback.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        ok ? FinverseTheme.ACCENT_GAIN : FinverseTheme.ACCENT_LOSS, 3),
                new EmptyBorder(8, 12, 8, 12)));
    }

    private void doDeposit() {
        try {
            trading.deposit(trader, new BigDecimal("500"));
            SoundManager.get().play(SoundManager.DEPOSIT);
            if (onBalanceChanged != null) onBalanceChanged.run();
            host.reactRight("Vault woke up! +$500 practice coins.");
            showFeedback(true, "Deposit complete — balance went up.");
            stepIndex++;
            TimerDelay.run(600, this::showStep);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void doBuy() {
        try {
            ensureFinnStock();
            trading.buyStock(trader, "FINN", 2, true);
            SoundManager.get().play(SoundManager.TRADE_BUY);
            if (onBalanceChanged != null) onBalanceChanged.run();
            host.reactRight("Two FINN slices are yours!");
            showFeedback(true, "Buy complete — cash → shares.");
            stepIndex++;
            TimerDelay.run(600, this::showStep);
        } catch (Exception ex) {
            try {
                if (trader.getBalance().compareTo(new BigDecimal("50")) < 0) {
                    trading.deposit(trader, new BigDecimal("500"));
                    if (onBalanceChanged != null) onBalanceChanged.run();
                }
                ensureFinnStock();
                trading.buyStock(trader, "FINN", 2, true);
                SoundManager.get().play(SoundManager.TRADE_BUY);
                if (onBalanceChanged != null) onBalanceChanged.run();
                host.reactRight("Two FINN slices are yours!");
                stepIndex++;
                TimerDelay.run(600, this::showStep);
            } catch (Exception e2) {
                JOptionPane.showMessageDialog(this, e2.getMessage());
            }
        }
    }

    private void ensureFinnStock() throws Exception {
        try {
            trading.allStocks().stream()
                    .filter(s -> "FINN".equalsIgnoreCase(s.getSymbol()))
                    .findFirst()
                    .orElseGet(() -> {
                        try {
                            return trading.addStock("FINN", "Finn Practice Co", new BigDecimal("10.00"));
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    });
        } catch (RuntimeException re) {
            if (re.getCause() instanceof Exception ex) throw ex;
            throw re;
        }
    }

    private void finishUnit() {
        int before = trader.getLearnerUnit();
        learn.completeUnit(trader, unit);
        boolean firstClear = trader.getLearnerUnit() > before;
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(this);
        if (firstClear) {
            SoundManager.get().play(SoundManager.UNIT_COMPLETE);
            Y2KCelebration.show(frame,
                    "Window cleared!",
                    unit.title() + "<br/>+" + unit.xpReward() + " XP",
                    null);
            host.gestureCelebrate();
            host.say("Window cleared — see you on the next stretch of trail!");
        } else {
            host.say("Replay done — your progress stayed put. Ahead unlocks are safe.");
        }
        if (onUnitComplete != null) {
            onUnitComplete.accept(firstClear ? unit : null);
        }
    }

    private static final class TimerDelay {
        static void run(int ms, Runnable r) {
            javax.swing.Timer t = new javax.swing.Timer(ms, e -> r.run());
            t.setRepeats(false);
            t.start();
        }
    }
}
