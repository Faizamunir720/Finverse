package com.mycompany.finverse.ui;

import com.mycompany.finverse.model.FinnClosetCatalog;
import com.mycompany.finverse.model.FinnClosetCatalog.Outfit;
import com.mycompany.finverse.model.Session;
import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.service.FinnCompanionService.Mood;
import com.mycompany.finverse.service.FinnCompanionService.Stage;
import com.mycompany.finverse.service.FinnCosmeticService;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import javax.swing.ImageIcon;

/**
 * Pixel Finn — bible coin skeleton + one exclusive outfit (never mixable slots).
 * <p>
 * Signature: notch (UL), left tilt, asymmetrical eyes, milled rim, stubby limbs.
 * Outfit layers are self-contained in {@link FinnOutfitArt}.
 */
public final class PixelFinn {
    public static final int GRID_W = 40;
    public static final int GRID_H = 44;

    private static final Color OUT = FinnOutfitArt.OUT;
    private static final Color FACE_HI = FinnOutfitArt.FACE_HI;
    private static final Color FACE_LO = FinnOutfitArt.FACE_LO;
    private static final Color BLUSH = FinnOutfitArt.BLUSH;
    private static final Color LIMB = FinnOutfitArt.LIMB;
    private static final Color LIMB_DK = Color.decode("#6B4423");
    private static final Color EYE_W = Color.WHITE;

    private PixelFinn() {}

    public static Outfit sessionOutfit() {
        if (Session.getCurrentUser() instanceof Trader t) {
            return FinnCosmeticService.equipped(String.valueOf(t.getId()));
        }
        return FinnCosmeticService.equipped("anon");
    }

    public static void paint(Graphics2D g2, int cx, int cy, int scale,
                             Stage stage, Mood mood, int phase,
                             boolean blink, String fidget) {
        paint(g2, cx, cy, scale, stage, mood, phase, blink, fidget, sessionOutfit());
    }

    public static void paint(Graphics2D g2, int cx, int cy, int scale,
                             Stage stage, Mood mood, int phase,
                             boolean blink, String fidget, Outfit outfit) {
        if (outfit == null) {
            outfit = FinnClosetCatalog.defaultOutfit();
        }
        Graphics2D g = (Graphics2D) g2.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        int s = Math.max(2, scale);
        int bob = (int) (Math.sin(phase * 0.12) * s);
        int ox = cx - (GRID_W / 2) * s;
        int oy = cy - (GRID_H / 2) * s + bob;

        // Default left tilt (~6°) around coin center — bible signature
        AffineTransform tilt = AffineTransform.getRotateInstance(
                Math.toRadians(-6), cx, cy + bob);
        g.transform(tilt);

        FinnOutfitArt.paintBack(g, ox, oy, s, outfit, phase);
        paintStageFlair(g, ox, oy, s, stage, phase);
        paintArms(g, ox, oy, s, mood, fidget, phase, outfit);
        paintCoinBody(g, ox, oy, s, outfit);
        paintFace(g, ox, oy, s, mood, blink || "yawn".equals(fidget));
        FinnOutfitArt.paintDress(g, ox, oy, s, outfit);
        paintFeet(g, ox, oy, s);
        FinnOutfitArt.paintFront(g, ox, oy, s, outfit, phase);

        if (mood == Mood.WORRIED) {
            px(g, ox, oy, s, 30, 8, 2, 3, FinverseTheme.ACCENT_INFO);
            px(g, ox, oy, s, 31, 11, 1, 1, FinverseTheme.ACCENT_INFO);
        }
        if (mood == Mood.SLEEPY || mood == Mood.RESTING) {
            px(g, ox, oy, s, 32, 4, 2, 2, FinverseTheme.CHROME_ACCENT);
            px(g, ox, oy, s, 34, 2, 2, 2, FinverseTheme.CHROME_ACCENT);
            px(g, ox, oy, s, 35, 1, 1, 1, Color.WHITE);
        }
        g.dispose();
    }

    public static ImageIcon toIcon(Stage stage, Mood mood, int px) {
        int size = Math.max(32, px);
        BufferedImage bi = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = bi.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        int scale = Math.max(2, size / 36);
        paint(g, size / 2, size / 2 + scale, scale, stage, mood, 12, false, null);
        g.dispose();
        return new ImageIcon(bi);
    }

    public static ImageIcon toIcon(Mood mood, int px) {
        return toIcon(Stage.COPPER, mood, px);
    }

    /** Preview a specific outfit in the closet (does not change equipped). */
    public static ImageIcon toIcon(Outfit outfit, Mood mood, int px) {
        int size = Math.max(32, px);
        BufferedImage bi = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = bi.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        int scale = Math.max(2, size / 36);
        paint(g, size / 2, size / 2 + scale, scale, Stage.COPPER, mood, 12, false, null, outfit);
        g.dispose();
        return new ImageIcon(bi);
    }

    private static void paintStageFlair(Graphics2D g, int ox, int oy, int s, Stage stage, int phase) {
        // Soft stage sparkle only — never a second hat competing with outfits
        int spark = (phase / 7) % 2;
        switch (stage) {
            case PLATINUM, DIAMOND -> {
                px(g, ox, oy, s, 18, spark, 2, 2, Color.WHITE);
                px(g, ox, oy, s, 22, 2 + spark, 2, 2, FinverseTheme.ACCENT_INFO);
            }
            default -> {
            }
        }
    }

    private static void paintCoinBody(Graphics2D g, int ox, int oy, int s, Outfit outfit) {
        Color rim = FinnOutfitArt.bodyRim(outfit);
        Color rimLt = Color.decode("#B8893A");
        Color gold = FinnOutfitArt.bodyGold(outfit);
        Color face = FinnOutfitArt.bodyFace(outfit);
        Color faceMid = Color.decode("#E0B060");
        if ("silver_sparkle".equals(outfit.id())) {
            rimLt = FinnOutfitArt.SILVER_HI;
            faceMid = FinnOutfitArt.SILVER;
        } else if ("default_copper".equals(outfit.id())) {
            gold = Color.decode("#C9853A");
            face = Color.decode("#E8B070");
            faceMid = Color.decode("#D4A05A");
            rim = Color.decode("#8C5A28");
            rimLt = Color.decode("#B87840");
        }

        int cx = 19;
        int cy = 20;
        int rOut = 16;
        int rIn = 13;

        // Outer rim + milled ridges
        for (int y = 0; y < GRID_H; y++) {
            for (int x = 0; x < GRID_W; x++) {
                int dx = x - cx;
                int dy = y - cy;
                int d2 = dx * dx + dy * dy;
                if (d2 <= rOut * rOut && d2 > rIn * rIn) {
                    Color c = (dx + dy < -4) ? rimLt : (dx + dy > 8 ? rim : gold);
                    px(g, ox, oy, s, x, y, 1, 1, c);
                }
            }
        }
        // Outline
        for (int y = 0; y < GRID_H; y++) {
            for (int x = 0; x < GRID_W; x++) {
                int dx = x - cx;
                int dy = y - cy;
                int d2 = dx * dx + dy * dy;
                if (d2 <= (rOut + 1) * (rOut + 1) && d2 > rOut * rOut) {
                    px(g, ox, oy, s, x, y, 1, 1, OUT);
                }
            }
        }
        // Milled edge notches on rim
        for (int a = 0; a < 360; a += 15) {
            double rad = Math.toRadians(a);
            int x = cx + (int) Math.round(Math.cos(rad) * rOut);
            int y = cy + (int) Math.round(Math.sin(rad) * rOut);
            px(g, ox, oy, s, x, y, 1, 1, OUT);
        }
        // Inner face
        for (int y = 0; y < GRID_H; y++) {
            for (int x = 0; x < GRID_W; x++) {
                int dx = x - cx;
                int dy = y - cy;
                int d2 = dx * dx + dy * dy;
                if (d2 <= rIn * rIn) {
                    Color c = face;
                    if (dx + dy < -6) {
                        c = FACE_HI;
                    } else if (dx + dy > 10) {
                        c = FACE_LO;
                    } else if (d2 > (rIn - 2) * (rIn - 2)) {
                        c = faceMid;
                    }
                    px(g, ox, oy, s, x, y, 1, 1, c);
                }
            }
        }
        px(g, ox, oy, s, 12, 12, 5, 3, FACE_HI);
        px(g, ox, oy, s, 13, 11, 3, 1, Color.decode("#FFF0C8"));
        // Inner etch
        for (int a = 0; a < 360; a += 12) {
            double rad = Math.toRadians(a);
            int x = cx + (int) Math.round(Math.cos(rad) * (rIn - 1));
            int y = cy + (int) Math.round(Math.sin(rad) * (rIn - 1));
            if ((a / 12) % 2 == 0) {
                px(g, ox, oy, s, x, y, 1, 1, faceMid);
            }
        }
        // Signature notch / chip (upper-left)
        Color cut = FinverseTheme.BG_CANVAS;
        px(g, ox, oy, s, 6, 6, 5, 3, cut);
        px(g, ox, oy, s, 5, 7, 3, 3, cut);
        px(g, ox, oy, s, 7, 8, 3, 2, rim);
        px(g, ox, oy, s, 8, 9, 2, 1, FACE_LO);
    }

    private static void paintFace(Graphics2D g, int ox, int oy, int s, Mood mood, boolean blink) {
        if (mood == Mood.PROUD || mood == Mood.HAPPY || mood == Mood.CALM) {
            px(g, ox, oy, s, 11, 22, 3, 2, BLUSH);
            px(g, ox, oy, s, 25, 23, 3, 2, BLUSH);
        }

        if (blink || mood == Mood.SLEEPY || mood == Mood.RESTING) {
            px(g, ox, oy, s, 12, 16, 4, 1, OUT);
            px(g, ox, oy, s, 22, 18, 3, 1, OUT);
            if (mood == Mood.SLEEPY || mood == Mood.RESTING) {
                px(g, ox, oy, s, 18, 24, 3, 3, OUT);
                px(g, ox, oy, s, 19, 25, 1, 1, FinnOutfitArt.FACE);
            } else {
                smile(g, ox, oy, s);
            }
            return;
        }

        switch (mood) {
            case PROUD, HAPPY -> {
                px(g, ox, oy, s, 12, 16, 1, 1, OUT);
                px(g, ox, oy, s, 13, 15, 2, 1, OUT);
                px(g, ox, oy, s, 15, 16, 1, 1, OUT);
                px(g, ox, oy, s, 22, 18, 1, 1, OUT);
                px(g, ox, oy, s, 23, 17, 2, 1, OUT);
                if (mood == Mood.PROUD) {
                    px(g, ox, oy, s, 17, 24, 5, 3, OUT);
                    px(g, ox, oy, s, 18, 25, 3, 1, FinnOutfitArt.FACE);
                } else {
                    smile(g, ox, oy, s);
                }
            }
            case WORRIED -> {
                px(g, ox, oy, s, 12, 15, 4, 4, EYE_W);
                px(g, ox, oy, s, 13, 16, 2, 2, OUT);
                px(g, ox, oy, s, 22, 18, 2, 2, EYE_W);
                px(g, ox, oy, s, 22, 18, 2, 2, OUT);
                px(g, ox, oy, s, 12, 14, 3, 1, OUT);
                px(g, ox, oy, s, 16, 26, 1, 1, OUT);
                px(g, ox, oy, s, 17, 25, 4, 1, OUT);
                px(g, ox, oy, s, 21, 26, 1, 1, OUT);
            }
            default -> {
                // Asymmetrical: left eye larger/higher; right smaller/lower
                px(g, ox, oy, s, 12, 15, 4, 4, EYE_W);
                px(g, ox, oy, s, 13, 16, 2, 2, OUT);
                px(g, ox, oy, s, 14, 16, 1, 1, EYE_W);
                px(g, ox, oy, s, 22, 18, 2, 2, EYE_W);
                px(g, ox, oy, s, 22, 18, 2, 2, OUT);
                smile(g, ox, oy, s);
            }
        }
    }

    private static void smile(Graphics2D g, int ox, int oy, int s) {
        px(g, ox, oy, s, 16, 24, 1, 1, OUT);
        px(g, ox, oy, s, 17, 25, 4, 1, OUT);
        px(g, ox, oy, s, 21, 24, 1, 1, OUT);
    }

    private static void paintFeet(Graphics2D g, int ox, int oy, int s) {
        px(g, ox, oy, s, 12, 38, 6, 3, LIMB);
        px(g, ox, oy, s, 22, 38, 6, 3, LIMB);
        px(g, ox, oy, s, 12, 40, 6, 2, LIMB_DK);
        px(g, ox, oy, s, 22, 40, 6, 2, LIMB_DK);
        px(g, ox, oy, s, 13, 38, 2, 1, FACE_HI);
        px(g, ox, oy, s, 23, 38, 2, 1, FACE_HI);
    }

    private static void paintArms(Graphics2D g, int ox, int oy, int s, Mood mood, String fidget,
                                  int phase, Outfit outfit) {
        // Diamond hands / gloves replace stubby arms visually
        if (outfit != null && "diamond_hands".equals(outfit.id())) {
            return;
        }
        boolean up = mood == Mood.PROUD || mood == Mood.HAPPY || "stretch".equals(fidget);
        boolean lookL = "lookLeft".equals(fidget);
        boolean lookR = "lookRight".equals(fidget);
        int bob = (phase / 10) % 2;

        if (up) {
            px(g, ox, oy, s, 2, 12 + bob, 5, 3, LIMB);
            px(g, ox, oy, s, 33, 12 + bob, 5, 3, LIMB);
            px(g, ox, oy, s, 2, 14 + bob, 5, 1, LIMB_DK);
            px(g, ox, oy, s, 33, 14 + bob, 5, 1, LIMB_DK);
        } else if (lookL) {
            px(g, ox, oy, s, 1, 20, 5, 3, LIMB);
            px(g, ox, oy, s, 34, 22, 4, 3, LIMB);
        } else if (lookR) {
            px(g, ox, oy, s, 2, 22, 4, 3, LIMB);
            px(g, ox, oy, s, 34, 20, 5, 3, LIMB);
        } else {
            px(g, ox, oy, s, 1, 22, 5, 3, LIMB);
            px(g, ox, oy, s, 34, 22, 5, 3, LIMB);
            px(g, ox, oy, s, 1, 24, 5, 1, LIMB_DK);
            px(g, ox, oy, s, 34, 24, 5, 1, LIMB_DK);
        }
    }

    private static void px(Graphics2D g, int ox, int oy, int s, int gx, int gy, int gw, int gh, Color c) {
        g.setColor(c);
        g.fillRect(ox + gx * s, oy + gy * s, gw * s, gh * s);
    }
}
