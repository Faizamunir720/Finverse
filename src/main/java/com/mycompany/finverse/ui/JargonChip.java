package com.mycompany.finverse.ui;

import com.mycompany.finverse.model.Session;
import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.model.VaultTrail;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;

/**
 * Shows plain English until the learner's Vault unit unlocks the formal term.
 * Tap always expands the full definition.
 */
public class JargonChip extends JLabel {
    private final String key;

    public JargonChip(String key) {
        this(key, null);
    }

    public JargonChip(String key, String ignoredDisplay) {
        this.key = key == null ? "" : key.toLowerCase();
        setFont(FinverseTheme.vt(18));
        setForeground(FinverseTheme.BRAND_POP);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText("Tap for meaning");
        refreshText();
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                JOptionPane.showMessageDialog(JargonChip.this,
                        VaultTrail.jargon(JargonChip.this.key),
                        "Finn translates",
                        JOptionPane.INFORMATION_MESSAGE,
                        PixelFinn.toIcon(
                                com.mycompany.finverse.service.FinnCompanionService.Mood.CALM, 48));
            }
        });
    }

    public void refreshText() {
        Trader t = Session.getCurrentUser() instanceof Trader tr ? tr : null;
        String shown = VaultTrail.displayFor(t, key);
        setText("<html><u>" + shown + "</u></html>");
    }
}
