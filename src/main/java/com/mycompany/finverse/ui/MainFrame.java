package com.mycompany.finverse.ui;

import com.mycompany.finverse.model.Person;
import com.mycompany.finverse.model.Role;
import com.mycompany.finverse.model.Session;
import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.model.VaultTrail;
import com.mycompany.finverse.service.AuthService;
import com.mycompany.finverse.service.LearnProgressService;
import com.mycompany.finverse.service.OptionsService;
import com.mycompany.finverse.service.SeasonService;
import com.mycompany.finverse.service.TradingService;
import com.mycompany.finverse.util.ConfigLoader;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.math.BigDecimal;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/** Main hub — Play-first Vault Trail, big Finn, gated gym. */
public class MainFrame extends JFrame {
    private final AuthService authService = new AuthService();
    private final TradingService tradingService = new TradingService();
    private final LearnProgressService learnProgress = new LearnProgressService();
    private final OptionsService optionsService;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new GridPanel();
    private final JLabel userMeta = new JLabel();
    private final AnimatedFinnStage headerFinn = new AnimatedFinnStage(96, true);
    private final JPanel nav = new TexturedNav();
    private final AnimatedFinnStage navFinn = new AnimatedFinnStage(200);
    private String currentNav = "play";

    private VaultHomePanel vaultHomePanel;
    private LessonPlayPanel lessonPlayPanel;
    private OnboardingPanel onboardingPanel;
    private WalletPanel walletPanel;
    private TradePanel tradePanel;
    private OptionsPanel optionsPanel;
    private ChartsPanel chartsPanel;
    private AiMentorPanel aiPanel;
    private OrdersPanel ordersPanel;
    private WatchlistPanel watchlistPanel;
    private ProfilePanel profilePanel;
    private LeaderboardPanel leaderboardPanel;
    private FinnClosetPanel finnClosetPanel;
    private StickerBookPanel stickerBookPanel;
    private StoryChaptersPanel storyPanel;
    private AdminPanel adminPanel;
    private MarketWirePanel wirePanel;
    private final SeasonService seasonService = new SeasonService();
    private final JLabel seasonBanner = new JLabel(" ", SwingConstants.CENTER);
    private javax.swing.Timer seasonTimer;

    public MainFrame(OptionsService optionsService) {
        this.optionsService = optionsService;
        setTitle(ConfigLoader.appTitle());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(10, 22, 10, 14));

        JLabel brand = new JLabel("FINVERSE");
        brand.setForeground(FinverseTheme.TEXT_PRIMARY);
        brand.setFont(FinverseTheme.pressStart(20));
        brand.setBorder(new EmptyBorder(0, 36, 0, 0)); // clear of left jar prop

        userMeta.setForeground(FinverseTheme.TEXT_PRIMARY);
        userMeta.setFont(FinverseTheme.vt(16));
        userMeta.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        // Dedicated Finn slot — never share FlowLayout with long meta text (was overlapping / clipping)
        headerFinn.setPreferredSize(new Dimension(108, 100));
        headerFinn.setMinimumSize(new Dimension(96, 96));
        headerFinn.setMaximumSize(new Dimension(120, 110));
        headerFinn.setToolTipText("Finn — tap for a fact or wink");

        JPanel metaCol = new JPanel();
        metaCol.setOpaque(false);
        metaCol.setLayout(new BoxLayout(metaCol, BoxLayout.Y_AXIS));
        metaCol.add(Box.createVerticalGlue());
        userMeta.setAlignmentX(RIGHT_ALIGNMENT);
        metaCol.add(userMeta);
        metaCol.add(Box.createVerticalGlue());

        JPanel east = new JPanel(new BorderLayout(14, 0));
        east.setOpaque(false);
        east.add(metaCol, BorderLayout.CENTER);
        east.add(headerFinn, BorderLayout.EAST);

        header.add(brand, BorderLayout.WEST);
        header.add(east, BorderLayout.EAST);

        // Playground masthead — visible coins/stars/bricks (not a flat pink strip)
        JPanel headerWrap = new JPanel(new BorderLayout()) {
            private int phase;
            {
                new javax.swing.Timer(55, e -> { phase++; repaint(); }).start();
            }
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                FinverseTextures.paintHeaderChrome((java.awt.Graphics2D) g,
                        getWidth(), getHeight(), phase);
            }
            @Override
            public boolean isOpaque() {
                return true;
            }
        };
        headerWrap.setPreferredSize(new Dimension(10, 118));
        headerWrap.setMinimumSize(new Dimension(10, 110));
        headerWrap.add(header, BorderLayout.CENTER);

        wirePanel = new MarketWirePanel();
        seasonBanner.setOpaque(true);
        seasonBanner.setBackground(Color.decode("#FEF3C7"));
        seasonBanner.setForeground(FinverseTheme.TEXT_PRIMARY);
        seasonBanner.setFont(FinverseTheme.vt(15));
        seasonBanner.setBorder(new EmptyBorder(6, 12, 6, 12));
        seasonBanner.setVisible(false);

        JPanel masthead = new JPanel(new BorderLayout());
        masthead.add(headerWrap, BorderLayout.NORTH);
        JPanel wireStack = new JPanel(new BorderLayout());
        wireStack.add(wirePanel, BorderLayout.NORTH);
        wireStack.add(seasonBanner, BorderLayout.SOUTH);
        masthead.add(wireStack, BorderLayout.SOUTH);
        add(masthead, BorderLayout.NORTH);

        // Wide nav so Finn is a main companion, not a tiny badge
        nav.setPreferredSize(new Dimension(230, 0));
        nav.setMinimumSize(new Dimension(220, 0));
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 2, FinverseTheme.TEXT_PRIMARY),
                new EmptyBorder(10, 8, 10, 8)));

        content.setLayout(cards);
        add(nav, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        seasonTimer = new javax.swing.Timer(60_000, e -> refreshSeasonBanner());
        seasonTimer.setInitialDelay(2_000);
        seasonTimer.start();

        rebuildForSession();
    }

    private void refreshSeasonBanner() {
        try {
            seasonService.tick();
            String msg = seasonService.bannerMessage();
            if (msg == null || msg.isBlank()) {
                seasonBanner.setVisible(false);
                return;
            }
            seasonBanner.setText(msg);
            seasonBanner.setVisible(true);
            Person user = Session.getCurrentUser();
            if (user instanceof Trader t && seasonService.needsSummaryPrompt()) {
                showSeasonSummary(t);
            }
            if (seasonService.isWipeDue() && user instanceof Trader t2) {
                showSeasonSummary(t2);
                seasonService.executeVaultReset("user_ack_or_due");
                refreshHeader();
                if (walletPanel != null) {
                    walletPanel.setTrader(t2);
                }
                if (tradePanel != null) {
                    tradePanel.setTrader(t2);
                }
                seasonBanner.setText("New season — fresh vault. Your XP, badges & stickers stayed.");
            }
        } catch (Exception ignored) {
        }
    }

    private void showSeasonSummary(Trader t) {
        if (!seasonService.needsSummaryPrompt() && !seasonService.isWipeDue()) {
            return;
        }
        SeasonService.SeasonSummary sum = seasonService.summaryFor(t);
        seasonService.markSummaryShown();
        String wipeLabel = seasonService.wipeAtLocalLabel();
        String body = "<html><body style='width:320px'>"
                + "<b>Season summary</b><br/><br/>"
                + "Final vault cash: $" + (sum != null ? sum.finalBalance() : t.getBalance()) + "<br/>"
                + "Holdings at snapshot: " + (sum != null ? sum.holdingCount() : "—") + "<br/>"
                + "Largest holding: " + (sum != null ? sum.bestSymbol() : "—") + "<br/><br/>"
                + "XP, level, stickers &amp; badges are <b>kept</b>.<br/>"
                + "Only practice cash &amp; holdings reset for a fresh vault.<br/><br/>"
                + (wipeLabel.isBlank() ? "" : ("Scheduled reset: " + wipeLabel))
                + "</body></html>";
        JOptionPane.showMessageDialog(this, body, "Season ending — new vault soon",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void rebuildForSession() {
        nav.removeAll();
        content.removeAll();
        Person user = Session.getCurrentUser();
        if (user == null) {
            return;
        }

        if (user.getRole() == Role.ADMIN) {
            adminPanel = new AdminPanel();
            content.add(adminPanel, "admin");
            addNav("Traders / System", "admin", true);
            addNav("Logout", "logout", false);
            cards.show(content, "admin");
            userMeta.setText(user.getName() + "  ·  ADMIN");
        } else {
            Trader trader = (Trader) user;
            migrateExistingPlayer(trader);
            Runnable bal = this::refreshHeader;

            vaultHomePanel = new VaultHomePanel(trader, this::openLesson);
            lessonPlayPanel = new LessonPlayPanel(trader, this::afterUnitComplete, bal);
            onboardingPanel = new OnboardingPanel(trader, this::afterOnboarding);
            walletPanel = new WalletPanel(trader, bal);
            tradePanel = new TradePanel(trader, bal, () -> {
                if (walletPanel != null) walletPanel.flashLossVisual();
                navFinn.reactLoss();
            });
            optionsPanel = new OptionsPanel(trader, bal);
            chartsPanel = new ChartsPanel(trader);
            aiPanel = new AiMentorPanel(trader);
            ordersPanel = new OrdersPanel(trader);
            watchlistPanel = new WatchlistPanel(trader);
            profilePanel = new ProfilePanel(trader);
            leaderboardPanel = new LeaderboardPanel();
            stickerBookPanel = new StickerBookPanel(trader);
            finnClosetPanel = new FinnClosetPanel(trader, () -> {
                headerFinn.refreshFromPortfolio();
                navFinn.refreshFromPortfolio();
            });
            storyPanel = new StoryChaptersPanel(trader);

            content.add(onboardingPanel, "onboard");
            content.add(vaultHomePanel, "play");
            content.add(lessonPlayPanel, "lesson");
            content.add(walletPanel, "wallet");
            content.add(tradePanel, "trade");
            content.add(optionsPanel, "options");
            content.add(chartsPanel, "analytics");
            content.add(aiPanel, "ai");
            content.add(ordersPanel, "orders");
            content.add(watchlistPanel, "watchlist");
            content.add(profilePanel, "profile");
            content.add(leaderboardPanel, "leaderboard");
            content.add(stickerBookPanel, "stickers");
            content.add(finnClosetPanel, "closet");
            content.add(storyPanel, "story");

            buildTraderNav(trader);

            if (!trader.isOnboardingDone()) {
                currentNav = "onboard";
                cards.show(content, "onboard");
            } else {
                currentNav = "play";
                cards.show(content, "play");
                vaultHomePanel.reload();
            }
            refreshHeader();
        }
        nav.revalidate();
        content.revalidate();
        repaint();
    }

    /**
     * Align learner_unit with real Vault XP. Never treat starter cash as progress.
     * Inflated units from old remaps are clamped down; unlocks follow the clamped value.
     * Progress is always read/written via users.learner_unit on login/save.
     */
    private void migrateExistingPlayer(Trader trader) {
        java.util.prefs.Preferences prefs = java.util.prefs.Preferences.userRoot().node("finverse/migrate");
        String clampKey = "vault-xp-clamp-v3-" + trader.getId();

        if (!prefs.getBoolean(clampKey, false)) {
            int inferred = inferVaultUnitFromXp(trader.getId());
            int stored = trader.getLearnerUnit();
            if (stored > inferred) {
                trader.setLearnerUnit(inferred);
                // Never played Vault → chapter 1 next (unit 0). Keep onboarding if they already met Finn.
                if (inferred == 0 && trader.getXp() < 15) {
                    trader.setOnboardingDone(false);
                }
                learnProgress.persist(trader);
            }
            prefs.putBoolean(clampKey, true);
            // Stop legacy trail12 remaps from re-inflating
            prefs.putBoolean("trail12-" + trader.getId(), true);
            prefs.putBoolean("newcomer-fix-v2-" + trader.getId(), true);
        }
    }

    private int inferVaultUnitFromXp(long userId) {
        try {
            java.util.List<String> reasons = new com.mycompany.finverse.dao.GamificationDao()
                    .xpReasonsWithPrefix(userId, "Vault:");
            return VaultTrail.inferCompletedFromXpReasons(reasons);
        } catch (Exception e) {
            return 0;
        }
    }

    private void buildTraderNav(Trader trader) {
        addNav("Play", "play", "play".equals(currentNav) || "lesson".equals(currentNav)
                || "onboard".equals(currentNav));
        addNav("Wallet", "wallet", "wallet".equals(currentNav));
        addNav("Trade", "trade", "trade".equals(currentNav));
        addNav("Stickers", "stickers", "stickers".equals(currentNav));
        addNav("Closet", "closet", "closet".equals(currentNav));
        // Dual quest paths confuse beginners (clear-goals research) — Story after early trail
        if (trader.getLearnerUnit() >= 3) {
            addNav("Story", "story", "story".equals(currentNav));
        }
        if (trader.canUseOrders()) {
            addNav("Orders", "orders", "orders".equals(currentNav));
        }
        if (trader.canUseWatchlist()) {
            addNav("Watch", "watchlist", "watchlist".equals(currentNav));
        }
        if (trader.canUseOptions()) {
            addNav("Options", "options", "options".equals(currentNav));
        }
        if (trader.canUseAnalytics()) {
            addNav("Charts", "analytics", "analytics".equals(currentNav));
        }
        addNav("Profile", "profile", "profile".equals(currentNav));
        if (trader.getLearnerUnit() >= 5) {
            addNav("Board", "leaderboard", "leaderboard".equals(currentNav));
        }
        if (trader.getLearnerUnit() >= 2) {
            addNav("Mentor", "ai", "ai".equals(currentNav));
        }
        addNav("Logout", "logout", false);

        nav.add(Box.createVerticalStrut(8));
        nav.add(Box.createVerticalGlue());
        navFinn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 380));
        navFinn.setPreferredSize(new Dimension(210, 360));
        nav.add(navFinn);
    }

    /** Sidebar with grain texture + sparkles instead of flat accent fill. */
    private static final class TexturedNav extends JPanel {
        private int phase;

        TexturedNav() {
            setOpaque(false);
            new javax.swing.Timer(70, e -> {
                phase++;
                repaint();
            }).start();
        }

        @Override
        protected void paintComponent(java.awt.Graphics g) {
            FinverseTextures.paintNavChrome((java.awt.Graphics2D) g, getWidth(), getHeight(), phase);
        }
    }

    private void afterOnboarding() {
        refreshHeader();
        currentNav = "play";
        cards.show(content, "play");
        if (vaultHomePanel != null) {
            vaultHomePanel.reload();
        }
        rebuildNavHighlight();
        navFinn.say("Vault Trail is live — hit Play next.");
    }

    /** Open next unit, or a cleared/current unit for play or replay. */
    private void openLesson(VaultTrail.Unit chosen) {
        Person u = Session.getCurrentUser();
        if (!(u instanceof Trader t)) {
            return;
        }
        if (!t.isOnboardingDone()) {
            cards.show(content, "onboard");
            return;
        }
        VaultTrail.Unit unit = chosen;
        if (unit == null) {
            unit = VaultTrail.nextFor(t);
        } else {
            // Cleared units (replay) OR the next unlocked one
            boolean cleared = unit.id() <= t.getLearnerUnit();
            boolean nextUp = unit.id() == t.getLearnerUnit() + 1;
            if (!cleared && !nextUp) {
                navFinn.say("That window is still locked — clear the ones before it first.");
                return;
            }
        }
        currentNav = "lesson";
        lessonPlayPanel.setTrader(t);
        if (unit == null) {
            lessonPlayPanel.startNext();
        } else {
            lessonPlayPanel.startUnit(unit);
            if (unit.id() <= t.getLearnerUnit()) {
                navFinn.say("Replay: " + unit.title());
            }
        }
        cards.show(content, "lesson");
        rebuildNavHighlight();
    }

    private void backToPlay() {
        refreshHeader();
        currentNav = "play";
        cards.show(content, "play");
        if (vaultHomePanel != null) {
            vaultHomePanel.reload();
        }
        rebuildNavHighlight();
    }

    /** After a Vault unit: celebrate → coach overlay on unlocked screen (if any). */
    private void afterUnitComplete(VaultTrail.Unit unit) {
        refreshHeader();
        if (unit == null) {
            backToPlay();
            return;
        }
        CoachOverlay.Mission mission = CoachOverlay.missionForUnit(
                unit.id(),
                () -> walletPanel != null ? walletPanel.coachDepositButton() : null,
                () -> tradePanel != null ? tradePanel.coachBuyButton() : null,
                () -> chartsPanel != null ? chartsPanel.coachFocus() : null,
                () -> ordersPanel != null ? ordersPanel.coachStopLossButton() : null,
                () -> watchlistPanel != null ? watchlistPanel.coachAddButton() : null,
                () -> optionsPanel != null ? optionsPanel.coachBuyButton() : null);

        if (mission == null) {
            backToPlay();
            navFinn.say("Nice clear! Keep going on the Vault Trail.");
            return;
        }

        currentNav = mission.cardKey();
        cards.show(content, mission.cardKey());
        if ("trade".equals(mission.cardKey()) && tradePanel != null) {
            tradePanel.reload();
            tradePanel.selectFirstRowForCoach();
        }
        if ("analytics".equals(mission.cardKey()) && chartsPanel != null) chartsPanel.reload();
        if ("orders".equals(mission.cardKey()) && ordersPanel != null) ordersPanel.reload();
        if ("watchlist".equals(mission.cardKey()) && watchlistPanel != null) watchlistPanel.reload();
        if ("options".equals(mission.cardKey()) && optionsPanel != null) optionsPanel.reload();
        if ("wallet".equals(mission.cardKey()) && walletPanel != null) walletPanel.setTrader(
                Session.getCurrentUser() instanceof Trader t ? t : null);
        rebuildNavHighlight();
        navFinn.say(mission.finnLine());

        SwingUtilities.invokeLater(() -> {
            javax.swing.JComponent target = mission.target().get();
            CoachOverlay.show(this, target, mission.finnLine(), () -> {
                refreshHeader();
                backToPlay();
                navFinn.say("Coach done — back to the Trail when you're ready.");
            });
        });
    }

    private void addNav(String label, String key, boolean selected) {
        JButton b = UiTheme.navButton(label, selected);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        b.setPreferredSize(new Dimension(140, 36));
        b.setAlignmentX(LEFT_ALIGNMENT);
        b.addActionListener(e -> {
            if ("logout".equals(key)) {
                logout();
                return;
            }
            Person u = Session.getCurrentUser();
            if (u instanceof Trader t) {
                if ("wallet".equals(key) && !t.canUseWallet()) {
                    gate("Wallet unlocks after unit 1 — Open Your Vault.", "play");
                    return;
                }
                if ("trade".equals(key) && !t.canUseTrade()) {
                    gate("Trade unlocks after unit 4 — Your First Share.", "play");
                    return;
                }
                if ("analytics".equals(key) && !t.canUseAnalytics()) {
                    gate("Charts unlock after unit 7 — Reading the Chart.", "play");
                    return;
                }
                if ("orders".equals(key) && !t.canUseOrders()) {
                    gate("Orders unlock after unit 9 — Plan Before You Panic.", "play");
                    return;
                }
                if ("watchlist".equals(key) && !t.canUseWatchlist()) {
                    gate("Watchlist unlocks after unit 10.", "play");
                    return;
                }
                if ("options".equals(key) && !t.canUseOptions()) {
                    gate("Options unlock after unit 11.", "play");
                    return;
                }
            }
            currentNav = key;
            cards.show(content, key);
            if ("play".equals(key) && vaultHomePanel != null) vaultHomePanel.reload();
            if ("lesson".equals(key)) openLesson(null);
            if ("analytics".equals(key) && chartsPanel != null) chartsPanel.reload();
            if ("ai".equals(key) && aiPanel != null) aiPanel.refreshAvailability();
            if ("admin".equals(key) && adminPanel != null) adminPanel.reload();
            if ("trade".equals(key) && tradePanel != null) tradePanel.reload();
            if ("options".equals(key) && optionsPanel != null) optionsPanel.reload();
            if ("orders".equals(key) && ordersPanel != null) ordersPanel.reload();
            if ("watchlist".equals(key) && watchlistPanel != null) watchlistPanel.reload();
            if ("profile".equals(key) && profilePanel != null) profilePanel.refresh();
            if ("leaderboard".equals(key) && leaderboardPanel != null) leaderboardPanel.reload();
            if ("stickers".equals(key) && stickerBookPanel != null) stickerBookPanel.reload();
            if ("story".equals(key) && storyPanel != null) storyPanel.reload();
            navFinn.refreshFromPortfolio();
            if (wirePanel != null) wirePanel.refresh();
            rebuildNavHighlight();
        });
        nav.add(b);
        nav.add(Box.createVerticalStrut(2));
    }

    private void gate(String msg, String fallback) {
        navFinn.say(msg);
        JOptionPane.showMessageDialog(this, msg, "Still locked",
                JOptionPane.INFORMATION_MESSAGE,
                PixelFinn.toIcon(com.mycompany.finverse.service.FinnCompanionService.Mood.CALM, 48));
        currentNav = fallback;
        cards.show(content, fallback);
        if (vaultHomePanel != null) {
            vaultHomePanel.reload();
        }
        rebuildNavHighlight();
    }

    private void rebuildNavHighlight() {
        Person user = Session.getCurrentUser();
        if (user == null) return;
        nav.removeAll();
        if (user.getRole() == Role.ADMIN) {
            addNav("Traders / System", "admin", "admin".equals(currentNav));
            addNav("Logout", "logout", false);
        } else {
            buildTraderNav((Trader) user);
        }
        nav.revalidate();
        nav.repaint();
    }

    private void refreshHeader() {
        Person user = Session.getCurrentUser();
        if (user instanceof Trader t) {
            try {
                t = tradingService.refreshTrader(t.getId());
                Session.setCurrentUser(t);
                if (vaultHomePanel != null) vaultHomePanel.setTrader(t);
                if (lessonPlayPanel != null) lessonPlayPanel.setTrader(t);
                if (walletPanel != null) walletPanel.setTrader(t);
                if (tradePanel != null) tradePanel.setTrader(t);
                if (optionsPanel != null) optionsPanel.setTrader(t);
                if (chartsPanel != null) chartsPanel.setTrader(t);
                if (aiPanel != null) aiPanel.setTrader(t);
                if (ordersPanel != null) ordersPanel.setTrader(t);
                if (watchlistPanel != null) watchlistPanel.setTrader(t);
                if (profilePanel != null) profilePanel.setTrader(t);
                if (stickerBookPanel != null) stickerBookPanel.setTrader(t);
                if (finnClosetPanel != null) finnClosetPanel.setTrader(t);
                if (storyPanel != null) storyPanel.setTrader(t);

                // Multi-line so name / cash / streak never collide with Finn
                userMeta.setText("<html><div style='text-align:right'>"
                        + t.getName()
                        + "<br/>$" + t.getBalance().setScale(2)
                        + "<br/>streak " + t.getCheckinStreak()
                        + "</div></html>");
                headerFinn.refreshFromPortfolio();
                navFinn.refreshFromPortfolio();
                if (wirePanel != null) wirePanel.refresh();
            } catch (Exception e) {
                userMeta.setText(user.getName());
            }
        }
    }

    private void logout() {
        authService.logout();
        dispose();
        SwingUtilities.invokeLater(() -> {
            AuthFrame auth = new AuthFrame(() -> {
                MainFrame main = new MainFrame(optionsService);
                main.setVisible(true);
            });
            auth.setVisible(true);
        });
    }
}
