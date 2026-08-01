package com.mycompany.finverse.ui;

import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.service.LearnProgressService;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.border.EmptyBorder;

/** First-run vibe check — personalizes Finn's tip tone (not a language placement test). */
public class OnboardingPanel extends JPanel {
    private final Trader trader;
    private final Runnable onDone;
    private final LearnProgressService learn = new LearnProgressService();
    private final AnimatedFinnStage finn = new AnimatedFinnStage(160);
    private final ButtonGroup goalGroup = new ButtonGroup();
    private final ButtonGroup fearGroup = new ButtonGroup();
    private final ButtonGroup timeGroup = new ButtonGroup();
    private JRadioButton goalCurious, goalJob, goalFomo;
    private JRadioButton fearLose, fearJargon, fearMiss;
    private JRadioButton t3, t5, t10;

    public OnboardingPanel(Trader trader, Runnable onDone) {
        this.trader = trader;
        this.onDone = onDone;
        setLayout(new BorderLayout(16, 12));
        setBackground(FinverseTheme.BG_CANVAS);
        UiTheme.pad(this);

        JLabel title = UiTheme.title("Hey — meet Finn");
        title.setForeground(FinverseTheme.BRAND_POP);
        JLabel sub = UiTheme.muted("Three quick picks so the vault feels like yours. Not a test.");

        finn.say("I'm Finn. Pick your vibe and I'll keep the Wire friendly.");

        JPanel form = new JPanel(new GridLayout(0, 1, 8, 10));
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(8, 0, 8, 0));

        form.add(label("What brings you?"));
        goalCurious = radio("Just curious about markets", goalGroup, true);
        goalJob = radio("School / career practice", goalGroup, false);
        goalFomo = radio("Tired of FOMO scrolling", goalGroup, false);
        form.add(goalCurious);
        form.add(goalJob);
        form.add(goalFomo);

        form.add(label("What freaks you out most?"));
        fearJargon = radio("Jargon & confusing screens", fearGroup, true);
        fearLose = radio("Losing money (even pretend)", fearGroup, false);
        fearMiss = radio("Missing the 'right' move", fearGroup, false);
        form.add(fearJargon);
        form.add(fearLose);
        form.add(fearMiss);

        form.add(label("Daily play window"));
        t3 = radio("3 minutes", timeGroup, false);
        t5 = radio("5 minutes", timeGroup, true);
        t10 = radio("10 minutes", timeGroup, false);
        form.add(t3);
        form.add(t5);
        form.add(t10);

        javax.swing.JButton go = PixelButton.primaryButton("Let's open the vault");
        go.addActionListener(e -> finish());

        JPanel left = new JPanel(new BorderLayout(8, 8));
        left.setOpaque(false);
        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(title, BorderLayout.NORTH);
        north.add(sub, BorderLayout.SOUTH);
        left.add(north, BorderLayout.NORTH);
        left.add(form, BorderLayout.CENTER);
        left.add(go, BorderLayout.SOUTH);

        add(left, BorderLayout.CENTER);
        add(finn, BorderLayout.EAST);
    }

    private JLabel label(String t) {
        JLabel l = new JLabel(t);
        l.setFont(FinverseTheme.pressStart(9));
        l.setForeground(FinverseTheme.TEXT_PRIMARY);
        return l;
    }

    private JRadioButton radio(String text, ButtonGroup g, boolean sel) {
        JRadioButton r = new JRadioButton(text, sel);
        r.setOpaque(false);
        r.setFont(FinverseTheme.vt(18));
        r.setForeground(FinverseTheme.TEXT_PRIMARY);
        g.add(r);
        return r;
    }

    private void finish() {
        String goal = goalJob.isSelected() ? "job" : goalFomo.isSelected() ? "fomo" : "curious";
        String fear = fearLose.isSelected() ? "lose" : fearMiss.isSelected() ? "miss" : "jargon";
        int mins = t3.isSelected() ? 3 : t10.isSelected() ? 10 : 5;
        learn.saveOnboarding(trader, goal, fear, mins);
        String tip = switch (fear) {
            case "lose" -> "We'll keep buys tiny and nets ready.";
            case "miss" -> "No rush — one vault step at a time.";
            default -> "I'll translate jargon when you tap pink words.";
        };
        finn.say(tip);
        onDone.run();
    }
}
