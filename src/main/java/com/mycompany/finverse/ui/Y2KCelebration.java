package com.mycompany.finverse.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/** Chunky Y2K celebration window — sticker fantasy. */
public final class Y2KCelebration {
    private Y2KCelebration() {}

    public static void show(JFrame parent, String title, String body, String iconName) {
        JDialog d = new JDialog(parent, true);
        d.setUndecorated(true);
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(FinverseTheme.CHROME_PRIMARY);
        root.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(FinverseTheme.TEXT_PRIMARY, 3),
                new EmptyBorder(18, 22, 18, 22)));

        JLabel chrome = new JLabel(" * FINVERSE * ");
        chrome.setFont(FinverseTheme.pressStart(10));
        chrome.setForeground(FinverseTheme.TEXT_PRIMARY);
        chrome.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel art = new JLabel(PixelFinn.toIcon(
                com.mycompany.finverse.service.FinnCompanionService.Stage.GOLD,
                com.mycompany.finverse.service.FinnCompanionService.Mood.PROUD, 96));
        art.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel head = new JLabel(title, SwingConstants.CENTER);
        head.setFont(FinverseTheme.pressStart(12));
        head.setForeground(FinverseTheme.BRAND_POP);

        JLabel msg = new JLabel("<html><center>" + body + "</center></html>", SwingConstants.CENTER);
        msg.setFont(FinverseTheme.vt(18));
        msg.setForeground(FinverseTheme.TEXT_PRIMARY);

        JPanel mid = new JPanel(new BorderLayout(8, 8));
        mid.setOpaque(false);
        mid.add(art, BorderLayout.NORTH);
        mid.add(head, BorderLayout.CENTER);
        mid.add(msg, BorderLayout.SOUTH);

        JButton ok = PixelButton.goldButton("Nice!");
        ok.addActionListener(e -> d.dispose());

        root.add(chrome, BorderLayout.NORTH);
        root.add(mid, BorderLayout.CENTER);
        root.add(ok, BorderLayout.SOUTH);

        d.setContentPane(root);
        d.setSize(new Dimension(380, 340));
        d.setLocationRelativeTo(parent);

        Timer t = new Timer(70, null);
        final int[] n = {0};
        t.addActionListener(e -> {
            art.setBorder(new EmptyBorder(n[0] % 2 == 0 ? 4 : 0, 0, n[0] % 2 == 0 ? 0 : 4, 0));
            if (++n[0] > 12) t.stop();
        });
        t.start();
        d.setVisible(true);
    }
}
