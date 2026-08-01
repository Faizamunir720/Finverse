package com.mycompany.finverse.ui;

import com.mycompany.finverse.audio.SoundManager;
import com.mycompany.finverse.model.FinnClosetCatalog;
import com.mycompany.finverse.model.FinnClosetCatalog.Outfit;
import com.mycompany.finverse.model.FinnClosetCatalog.Tier;
import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.service.FinnCompanionService.Mood;
import com.mycompany.finverse.service.FinnCosmeticService;
import com.mycompany.finverse.service.StickerWallet;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;

/**
 * Finn's Closet — buy/equip one complete trading outfit at a time.
 * Accessories never mix across looks. Stickers ≠ XP.
 */
public class FinnClosetPanel extends JPanel {
    private Trader trader;
    private final JLabel bal = new JLabel();
    private final AnimatedFinnStage preview = new AnimatedFinnStage(160, true);
    private final JLabel previewName = new JLabel(" ");
    private final JPanel catalog = new JPanel(new GridLayout(0, 2, 8, 8));
    private final Runnable onEquipped;

    public FinnClosetPanel(Trader trader, Runnable onEquipped) {
        this.trader = trader;
        this.onEquipped = onEquipped;
        setLayout(new BorderLayout(12, 12));
        setOpaque(false);
        UiTheme.pad(this);

        JLabel title = UiTheme.title("Finn's Closet");
        bal.setFont(FinverseTheme.vt(18));
        bal.setForeground(FinverseTheme.ACCENT_GOLD_DARK);

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(title, BorderLayout.WEST);
        north.add(bal, BorderLayout.EAST);

        JLabel tip = UiTheme.muted(
                "One complete look at a time — trading outfits never stack accessories. Stickers ≠ XP.");
        tip.setBorder(new EmptyBorder(4, 0, 8, 0));

        preview.setPreferredSize(new Dimension(180, 170));
        previewName.setFont(FinverseTheme.vt(14));
        previewName.setForeground(FinverseTheme.TEXT_SECONDARY);
        previewName.setHorizontalAlignment(JLabel.CENTER);

        JPanel stage = new JPanel(new BorderLayout());
        stage.setOpaque(false);
        stage.add(preview, BorderLayout.CENTER);
        stage.add(previewName, BorderLayout.SOUTH);

        catalog.setOpaque(false);
        JScrollPane scroll = new JScrollPane(catalog);
        scroll.setBorder(BorderFactory.createLineBorder(FinverseTheme.TEXT_PRIMARY, 2));
        scroll.getVerticalScrollBar().setUnitIncrement(18);

        JPanel center = new JPanel(new BorderLayout(12, 8));
        center.setOpaque(false);
        center.add(stage, BorderLayout.WEST);
        center.add(scroll, BorderLayout.CENTER);

        JPanel topBlock = new JPanel(new BorderLayout());
        topBlock.setOpaque(false);
        topBlock.add(north, BorderLayout.NORTH);
        topBlock.add(tip, BorderLayout.SOUTH);
        add(topBlock, BorderLayout.NORTH);
        add(new PanelChrome(center), BorderLayout.CENTER);
        reload();
    }

    public void setTrader(Trader t) {
        this.trader = t;
        reload();
    }

    public void reload() {
        if (trader == null) {
            return;
        }
        String uid = String.valueOf(trader.getId());
        bal.setText("★ Stickers: " + StickerWallet.balance(uid));
        Outfit eq = FinnCosmeticService.equipped(uid);
        previewName.setText(eq != null ? eq.name() : "Default Copper Finn");
        preview.refreshFromPortfolio();
        catalog.removeAll();
        for (Tier tier : Tier.values()) {
            JLabel tierLab = new JLabel(tier.label());
            tierLab.setFont(FinverseTheme.pressStart(9));
            tierLab.setForeground(tierColor(tier));
            catalog.add(tierLab);
            catalog.add(new JLabel(" "));
            for (Outfit outfit : FinnClosetCatalog.OUTFITS) {
                if (outfit.tier() != tier) {
                    continue;
                }
                catalog.add(outfitCard(outfit));
            }
        }
        catalog.revalidate();
        catalog.repaint();
        revalidate();
        repaint();
    }

    private JPanel outfitCard(Outfit outfit) {
        JPanel card = new JPanel(new BorderLayout(6, 2));
        card.setOpaque(true);
        card.setBackground(FinverseTheme.BG_PANEL);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(tierColor(outfit.tier()), 2),
                new EmptyBorder(6, 8, 6, 8)));

        String uid = String.valueOf(trader.getId());
        boolean owned = FinnCosmeticService.isOwned(uid, outfit);
        Outfit equipped = FinnCosmeticService.equipped(uid);
        boolean isEq = equipped != null && equipped.id().equals(outfit.id());

        JLabel thumb = new JLabel(PixelFinn.toIcon(outfit, Mood.CALM, 56));
        thumb.setPreferredSize(new Dimension(64, 64));

        JLabel name = new JLabel(outfit.name() + (isEq ? " ✓" : ""));
        name.setFont(FinverseTheme.vt(15));
        name.setForeground(FinverseTheme.TEXT_PRIMARY);

        JLabel meta = new JLabel(
                (outfit.stickerCost() == 0 ? "free" : outfit.stickerCost() + " ★")
                        + " · lv " + outfit.minLevel());
        meta.setFont(FinverseTheme.vt(13));
        meta.setForeground(FinverseTheme.TEXT_SECONDARY);

        JLabel blurb = new JLabel("<html><body style='width:140px'>" + outfit.blurb() + "</body></html>");
        blurb.setFont(FinverseTheme.vt(12));
        blurb.setForeground(FinverseTheme.TEXT_SECONDARY);

        JButton act;
        if (isEq) {
            act = PixelButton.goldButton("Wearing");
            act.setEnabled(false);
        } else if (owned || FinnCosmeticService.isFreeDefault(outfit)) {
            act = PixelButton.primaryButton("Equip");
            act.addActionListener(e -> {
                FinnCosmeticService.equip(uid, outfit);
                SoundManager.get().play(SoundManager.UI_CLICK);
                afterChange();
            });
        } else {
            act = PixelButton.gainButton("Buy");
            act.addActionListener(e -> {
                if (trader.getLevel() < outfit.minLevel()) {
                    JOptionPane.showMessageDialog(this,
                            "Need Finn level " + outfit.minLevel() + " first.");
                    return;
                }
                if (!FinnCosmeticService.purchase(uid, outfit, trader.getLevel())) {
                    JOptionPane.showMessageDialog(this,
                            "Not enough stickers. Clear ★ bonus questions on the trail!");
                    return;
                }
                SoundManager.get().play(SoundManager.BADGE_UNLOCK);
                afterChange();
            });
        }

        JPanel text = new JPanel(new GridLayout(0, 1, 0, 2));
        text.setOpaque(false);
        text.add(name);
        text.add(meta);
        text.add(blurb);

        JPanel mid = new JPanel(new BorderLayout(8, 0));
        mid.setOpaque(false);
        mid.add(thumb, BorderLayout.WEST);
        mid.add(text, BorderLayout.CENTER);

        card.add(mid, BorderLayout.CENTER);
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        south.setOpaque(false);
        south.add(act);
        card.add(south, BorderLayout.SOUTH);
        return card;
    }

    private void afterChange() {
        reload();
        if (onEquipped != null) {
            onEquipped.run();
        }
    }

    private static java.awt.Color tierColor(Tier t) {
        return switch (t) {
            case BEGINNER -> FinverseTheme.TEXT_SECONDARY;
            case INTERMEDIATE -> FinverseTheme.ACCENT_INFO;
            case ADVANCED -> FinverseTheme.BRAND_POP;
            case MASTER -> FinverseTheme.ACCENT_GOLD_DARK;
            case ELITE -> FinverseTheme.ACCENT_GAIN_DARK;
        };
    }
}
