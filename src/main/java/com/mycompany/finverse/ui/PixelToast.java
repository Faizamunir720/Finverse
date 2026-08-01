package com.mycompany.finverse.ui;

import java.awt.BorderLayout;
import java.awt.Window;
import javax.swing.JLabel;
import javax.swing.JWindow;
import javax.swing.Timer;

public final class PixelToast {
    private PixelToast() {}
    public static void show(Window owner, String message) {
        JWindow toast = new JWindow(owner); JLabel text = new JLabel("  " + message + "  ");
        text.setFont(FinverseTheme.vt(22)); text.setForeground(FinverseTheme.TEXT_PRIMARY);
        toast.add(new PanelChrome(text), BorderLayout.CENTER); toast.pack();
        toast.setLocation(owner.getX() + owner.getWidth() - toast.getWidth() - 20, owner.getY() + 35);
        toast.setVisible(true); new Timer(2600, e -> toast.dispose()) {{ setRepeats(false); }}.start();
    }
}
