package com.mycompany.finverse.model;

import java.util.List;
import java.util.Map;

/**
 * Vault Trail — zero-to-investor path (Zogo-style: plain language → short check → XP).
 * Research anchors: Investopedia/Fidelity beginner order (ownership before trading,
 * diversification before advanced orders); NGPF investing unit scaffolding;
 * teach concepts before jargon.
 */
public final class VaultTrail {
    public enum StepType { COMIC, QUIZ, ACTION_DEPOSIT, ACTION_BUY, DONE }

    /**
     * @param teachNote shown after a wrong answer (and reinforced on correct) —
     *                  Duolingo-style corrective feedback, not just “try again.”
     * @param stickerBonus if true, this quiz awards +1 sticker on success (no quiz XP);
     *                     exactly one per level should be flagged and marked in the UI.
     */
    public record Step(StepType type, String prompt, String[] choices, int correctIndex,
                       String finnLine, String jargonKey, String teachNote, boolean stickerBonus) {
        public static Step comic(String prompt, String finnLine) {
            return new Step(StepType.COMIC, prompt, null, -1, finnLine, null, null, false);
        }
        public static Step quiz(String prompt, String[] choices, int correct, String finnLine) {
            return new Step(StepType.QUIZ, prompt, choices, correct, finnLine, null, null, false);
        }
        public static Step quiz(String prompt, String[] choices, int correct, String finnLine,
                                String teachNote) {
            return new Step(StepType.QUIZ, prompt, choices, correct, finnLine, null, teachNote, false);
        }
        /** Flagged sticker-bonus question — awards sticker currency, not quiz XP. */
        public static Step stickerQuiz(String prompt, String[] choices, int correct, String finnLine) {
            return new Step(StepType.QUIZ, prompt, choices, correct, finnLine, null, null, true);
        }
        public static Step stickerQuiz(String prompt, String[] choices, int correct, String finnLine,
                                       String teachNote) {
            return new Step(StepType.QUIZ, prompt, choices, correct, finnLine, null, teachNote, true);
        }
        public static Step deposit(String prompt, String finnLine) {
            return new Step(StepType.ACTION_DEPOSIT, prompt, null, -1, finnLine, "balance", null, false);
        }
        public static Step buy(String prompt, String finnLine) {
            return new Step(StepType.ACTION_BUY, prompt, null, -1, finnLine, "share", null, false);
        }
    }

    public record Unit(int id, String title, String blurb, String stickerHint,
                       List<Step> steps, int xpReward, Integer unlocksFeatureUnit) {}

    /**
     * Formal term → min learner_unit before the live app may show the formal word.
     * Below that, UI shows plain English + tap-to-expand.
     */
    public static final Map<String, Integer> TERM_UNLOCK = Map.ofEntries(
            Map.entry("balance", 1),
            Map.entry("deposit", 1),
            Map.entry("withdraw", 1),
            Map.entry("share", 2),
            Map.entry("company", 2),
            Map.entry("market", 3),
            Map.entry("buy", 4),
            Map.entry("sell", 4),
            Map.entry("ask", 4),
            Map.entry("qty", 4),
            Map.entry("gain", 5),
            Map.entry("loss", 5),
            Map.entry("pnl", 5),
            Map.entry("diversify", 6),
            Map.entry("chart", 7),
            Map.entry("volatility", 8),
            Map.entry("limit", 9),
            Map.entry("stop-loss", 9),
            Map.entry("watchlist", 10),
            Map.entry("option", 11),
            Map.entry("concentration", 12),
            Map.entry("risk-adjusted", 12)
    );

    public static final List<Unit> UNITS = List.of(
            new Unit(1, "Open Your Vault",
                    "What a balance is — add and take out practice coins.",
                    "Vault stamp",
                    List.of(
                            Step.comic("Your vault holds practice coins. The number on screen is your balance — how much cash you have ready.",
                                    "Think of it like a jar on your desk."),
                            Step.comic("Deposit = put coins in. Withdraw = take coins out. Nothing here is real bank money.",
                                    "Safe to poke. Mistakes cost pride, not rent."),
                            Step.quiz("Your balance is…",
                                    new String[]{"How many friends you have", "How much cash is in your vault", "The stock price"}, 1,
                                    "Yep — cash in the jar.",
                                    "Balance = cash sitting in your vault right now — not friends, not a stock price."),
                            Step.quiz("Deposit means…",
                                    new String[]{"Take coins out", "Add coins in", "Buy a company"}, 1,
                                    "Coins in!",
                                    "Deposit = add practice coins into the vault. Withdraw is the opposite (take out)."),
                            Step.stickerQuiz("This app uses…",
                                    new String[]{"Real bank money", "Pretend practice money", "Only gold bars"}, 1,
                                    "Paper play money.",
                                    "Finverse is paper trading — pretend money so mistakes teach, they don't cost rent."),
                            Step.deposit("Tap to deposit $500 practice coins and wake the jar.",
                                    "Watch coins drop in!"),
                            Step.comic("Vault open. Wallet unlocked — go peek when you're ready.",
                                    "Proud of you.")
                    ), 25, 1),

            new Unit(2, "What's a Company Worth",
                    "Shares = tiny pieces of ownership. No buying yet.",
                    "Ownership stamp",
                    List.of(
                            Step.comic("A company is a business. A share is a tiny slice of that business — like a pizza slice of ownership.",
                                    "You don't need to trade yet — just get the idea."),
                            Step.comic("If a company does well, people often pay more for a slice. If it struggles, slices can cost less.",
                                    "Price is what people are willing to pay today."),
                            Step.quiz("A share is…",
                                    new String[]{"A loan to a friend", "A tiny piece of a company", "A video game skin"}, 1,
                                    "Ownership slice!",
                                    "A share is ownership — a tiny slice of a real business, not a loan and not a cosmetic."),
                            Step.quiz("Why might a share's price rise?",
                                    new String[]{"More people want that slice", "The moon is full", "You renamed your vault"}, 0,
                                    "Demand for the slice.",
                                    "Price rises when buyers are willing to pay more — usually because demand (or optimism) goes up."),
                            Step.stickerQuiz("In this unit we…",
                                    new String[]{"Buy 100 shares", "Learn ownership — no trade yet", "Place a stop-loss"}, 1,
                                    "Concepts first.",
                                    "Ownership comes before trading. Understand the slice before you spend coins on it.")
                    ), 25, null),

            new Unit(3, "Meet the Market",
                    "What a market is and why prices wiggle.",
                    "Market stamp",
                    List.of(
                            Step.comic("A market is a place where buyers and sellers meet — here, on a screen — to trade those slices.",
                                    "It's a busy town square for shares."),
                            Step.comic("Prices move because people change their minds: news, feelings, company updates, the weather of the world.",
                                    "Wiggles are normal."),
                            Step.quiz("A market is mainly…",
                                    new String[]{"A building that prints money", "Where people buy and sell shares", "Your wallet"}, 1,
                                    "Buyers + sellers.",
                                    "A market is where buyers and sellers meet to agree on a price — here, on a screen."),
                            Step.quiz("Prices wiggle because…",
                                    new String[]{"Computers are bored", "People's interest and news change", "Finn sneezes"}, 1,
                                    "Human + news weather.",
                                    "Prices move when humans change their minds — news, feelings, company updates. Wiggles are normal."),
                            Step.stickerQuiz("Seeing a price go down for a day means…",
                                    new String[]{"You personally failed forever", "Today's buyers and sellers agreed on a lower price", "The app is broken"}, 1,
                                    "Just today's agreement.",
                                    "A one-day drop is just today's agreement between buyers and sellers — not a lifelong verdict on you.")
                    ), 25, null),

            new Unit(4, "Your First Share",
                    "Buying and selling in plain words — Trade unlocks.",
                    "First Trade path",
                    List.of(
                            Step.comic("Buy = spend some cash to get slices. Sell = give slices back to get cash.",
                                    "Like swapping coins for pizza slices."),
                            Step.comic("Ask is the price you usually pay when buying. Qty is how many slices you already own.",
                                    "Small numbers are brave numbers."),
                            Step.quiz("Buy means…",
                                    new String[]{"Cash → shares", "Shares → cash", "Delete your account"}, 0,
                                    "Cash out, slices in.",
                                    "Buy = spend vault cash to get shares (ownership slices)."),
                            Step.quiz("Sell means…",
                                    new String[]{"Cash → shares", "Shares → cash", "Deposit"}, 1,
                                    "Slices out, cash in.",
                                    "Sell = give shares back and receive cash. Opposite of buy."),
                            Step.stickerQuiz("Qty on the board means…",
                                    new String[]{"Your streak", "How many you own", "Finn's age"}, 1,
                                    "Your pile.",
                                    "Qty (quantity) = how many shares of that symbol you already own."),
                            Step.buy("Guided buy: 2 FINN practice shares. Finn will cheer.",
                                    "Two tiny slices!"),
                            Step.comic("Trade Gym unlocked. Try small. We'll learn gains next.",
                                    "You did a real practice buy.")
                    ), 35, 4),

            new Unit(5, "Up, Down, Sideways",
                    "What going up or down means — before the word P&L.",
                    "Gain/Loss stamp",
                    List.of(
                            Step.comic("If your slices are worth more than you paid, you're 'up' (a gain). Worth less = 'down' (a loss).",
                                    "Feelings optional. Numbers first."),
                            Step.comic("Sideways = price barely moved. Not every day is a roller coaster — and that's okay.",
                                    "Calm days are still progress."),
                            Step.quiz("You're 'up' when…",
                                    new String[]{"Shares are worth more than you paid", "You deposited once", "Finn smiled"}, 0,
                                    "Value above cost.",
                                    "You're 'up' (a gain) when current value is higher than what you paid — paper profit."),
                            Step.quiz("A loss means…",
                                    new String[]{"The app banned you", "Shares are worth less than you paid (on paper)", "You must sell now"}, 1,
                                    "Paper down — not a demand to panic.",
                                    "A paper loss means value is below your cost. It is not an automatic order to sell."),
                            Step.stickerQuiz("Later you'll see 'P&L' — it just means…",
                                    new String[]{"Pizza & Lettuce", "Profit and Loss (up/down in money terms)", "Pink & Lavender"}, 1,
                                    "We'll use the formal label when you're ready.",
                                    "P&L = Profit & Loss — the formal label for up/down in money terms.")
                    ), 30, null),

            new Unit(6, "Don't Put All Your Coins in One Jar",
                    "Spread slices so one wiggle can't sink the whole vault.",
                    "Diversified vibe",
                    List.of(
                            Step.comic("If almost everything sits in one company, one bad day hits hard. Spreading across a few jars softens the bump.",
                                    "Finn likes shared jars."),
                            Step.comic("You don't need 50 stocks. Even two or three different companies is a start.",
                                    "Small steps count."),
                            Step.quiz("Putting all coins in one company…",
                                    new String[]{"Always wins", "Makes one wiggle hit harder", "Removes all fees"}, 1,
                                    "Concentration hurts."),
                            Step.quiz("A beginner-friendly move after one stock…",
                                    new String[]{"Buy a second different company", "Quit forever", "Only trade options"}, 0,
                                    "Two jars > one."),
                            Step.stickerQuiz("Diversifying means…",
                                    new String[]{"Spreading money across more than one place", "Buying the same stock twice", "Withdrawing everything"}, 0,
                                    "Spread the risk.")
                    ), 30, null),

            new Unit(7, "Reading the Chart",
                    "What a price chart shows — Charts unlock.",
                    "Chart stamp",
                    List.of(
                            Step.comic("A chart is a drawing of price over time — left = earlier, right = later, up = higher price.",
                                    "A storyline of the price."),
                            Step.comic("Zoom out before you zoom in. One spiky hour is weather; months are climate.",
                                    "Don't judge a book by one page."),
                            Step.quiz("On a typical chart, up means…",
                                    new String[]{"Higher price", "More friends", "Market closed"}, 0,
                                    "Higher."),
                            Step.quiz("Charts help you…",
                                    new String[]{"See how price moved over time", "Print money", "Skip learning"}, 0,
                                    "History of the wiggle."),
                            Step.stickerQuiz("Charts panel is unlocked — use it to…",
                                    new String[]{"Watch your portfolio's path", "Delete stocks", "Change Finn's name"}, 0,
                                    "Go peek when ready.")
                    ), 30, 7),

            new Unit(8, "Weather a Dip",
                    "Holding through a wobble can be a skill — not always a fire alarm.",
                    "Steady Hands",
                    List.of(
                            Step.comic("A dip is when price falls for a bit. Sometimes it's noise. Sometimes it's a real warning — practice noticing without panic-selling instantly.",
                                    "Breath first."),
                            Step.comic("In Finverse, holding through a simulated drop can earn Steady Hands energy — practice, not a dare to ignore all risk.",
                                    "Courage ≠ recklessness."),
                            Step.quiz("A short dip always means…",
                                    new String[]{"You must sell immediately", "Price fell for a bit — context matters", "Finn is angry"}, 1,
                                    "Context."),
                            Step.quiz("Panic-selling every wiggle…",
                                    new String[]{"Teaches calm", "Often teaches fear more than skill", "Removes all risk forever"}, 1,
                                    "Fear loop."),
                            Step.stickerQuiz("Weathering a dip practice is about…",
                                    new String[]{"Never selling ever", "Not treating every wiggle as an emergency", "Ignoring your vault"}, 1,
                                    "Steady hands.")
                    ), 30, null),

            new Unit(9, "Plan Before You Panic",
                    "Plans you set in advance — then we name limit & stop-loss.",
                    "Safety plan",
                    List.of(
                            Step.comic("A plan in advance beats a scared decision in the moment. Example: 'If price falls to X, sell automatically.'",
                                    "Write the rule when you're calm."),
                            Step.comic("That automatic sell line is called a stop-loss. A limit is 'only buy/sell if price reaches my chosen number.'",
                                    "Orders panel unlocks for these plans."),
                            Step.quiz("Setting a plan before the wobble helps you…",
                                    new String[]{"Avoid deciding only from panic", "Guarantee profit", "Skip fees"}, 0,
                                    "Calm rules."),
                            Step.quiz("A stop-loss is best framed as…",
                                    new String[]{"A safety net line you chose earlier", "A free money button", "A type of deposit"}, 0,
                                    "Net under the tightrope."),
                            Step.stickerQuiz("A limit order means…",
                                    new String[]{"Trade only near a price you chose", "Delete your shares", "Close the market"}, 0,
                                    "Your chosen price gate.")
                    ), 40, 9),

            new Unit(10, "Keeping an Eye Out",
                    "Watchlists — follow symbols without buying yet.",
                    "Watch stamp",
                    List.of(
                            Step.comic("A watchlist is a notepad of companies you're curious about — no need to buy them yet.",
                                    "Looking is free."),
                            Step.comic("Use it to practice noticing price moves without spending coins.",
                                    "Scout mode."),
                            Step.quiz("A watchlist lets you…",
                                    new String[]{"Track symbols without buying", "Print cash", "Skip diversification"}, 0,
                                    "Scout."),
                            Step.quiz("Watchlist unlocks now — good for…",
                                    new String[]{"Curious watching first", "Forced buying", "Hiding losses"}, 0,
                                    "Curiosity."),
                            Step.stickerQuiz("Watching before buying helps beginners…",
                                    new String[]{"Learn the rhythm with less pressure", "Guarantee gains", "Avoid all learning"}, 0,
                                    "Low-pressure learning.")
                    ), 25, 10),

            new Unit(11, "Betting on a Direction",
                    "Simplified options — a side bet on up or down (advanced).",
                    "Options tasting",
                    List.of(
                            Step.comic("Options are like tickets about where a price might go — more advanced than owning shares. Finverse keeps them tiny and educational.",
                                    "Taste, don't gorge."),
                            Step.comic("Call ≈ ticket that likes 'up.' Put ≈ ticket that likes 'down.' You can lose the ticket cost — treat it as practice.",
                                    "Training wheels on."),
                            Step.quiz("In Finverse, options are…",
                                    new String[]{"Advanced practice tools", "Risk-free forever money", "The same as deposits"}, 0,
                                    "Practice."),
                            Step.quiz("A simple way to think of a call…",
                                    new String[]{"A ticket that likes price up", "A type of withdraw", "Finn's hat"}, 0,
                                    "Up-leaning ticket."),
                            Step.stickerQuiz("Beginners should treat options as…",
                                    new String[]{"Optional advanced tasting", "Required day one", "Better than diversifying"}, 0,
                                    "Optional.")
                    ), 35, 11),

            new Unit(12, "Reading the Room",
                    "Concentration risk & risk-adjusted return — formal labels unlock.",
                    "Risk room",
                    List.of(
                            Step.comic("Concentration risk = how much of your bag sits in one place. High = Finn gets uneasy.",
                                    "Same idea as one jar — now with the real label."),
                            Step.comic("Risk-adjusted return asks: 'Was the gain worth the bumps?' Not just 'who made the most.'",
                                    "Leaderboard cares about this."),
                            Step.quiz("Concentration risk is high when…",
                                    new String[]{"One holding dominates your bag", "You have a long streak", "Markets are open"}, 0,
                                    "One jar heaviness."),
                            Step.quiz("Risk-adjusted thinking prefers…",
                                    new String[]{"Smooth skill over lucky spikes", "Only max profit", "Ignoring dips forever"}, 0,
                                    "Quality of the ride."),
                            Step.stickerQuiz("You're ready to see these terms on Charts and the Board.",
                                    new String[]{"True — labels unlock with this unit", "False — never show them", "Only admins see them"}, 0,
                                    "Welcome to the room.")
                    ), 40, 12)
    );

    public static Unit byId(int id) {
        return UNITS.stream().filter(u -> u.id() == id).findFirst().orElse(null);
    }

    public static Unit nextFor(Trader t) {
        return byId(t.getLearnerUnit() + 1);
    }

    /** True if this unit is cleared or is the next one to play (can open / replay). */
    public static boolean isAccessible(Trader t, int unitId) {
        if (t == null || unitId < 1 || unitId > UNITS.size()) return false;
        return unitId <= t.getLearnerUnit() + 1;
    }

    /**
     * Infer highest completed unit from Vault XP reason strings.
     * Clamps inflated learner_unit after bad migrations. Unknown Vault reasons ignored.
     */
    public static int inferCompletedFromXpReasons(java.util.Collection<String> reasons) {
        if (reasons == null || reasons.isEmpty()) return 0;
        // Old 5-unit trail titles → nearest 12-unit id
        java.util.Map<String, Integer> legacy = java.util.Map.of(
                "Vault: Don't One-Jar", 6,
                "Vault: Weather a Dip", 8,
                "Vault: Safety Net", 9
        );
        int max = 0;
        for (String r : reasons) {
            if (r == null || !r.startsWith("Vault:")) continue;
            Integer leg = legacy.get(r);
            if (leg != null) {
                max = Math.max(max, leg);
                continue;
            }
            for (Unit u : UNITS) {
                if (("Vault: " + u.title()).equals(r)) {
                    max = Math.max(max, u.id());
                    break;
                }
            }
        }
        return max;
    }

    public static String plainLabel(String key) {
        return switch (key == null ? "" : key.toLowerCase()) {
            case "balance" -> "cash in vault";
            case "deposit" -> "add coins";
            case "withdraw" -> "take coins out";
            case "share" -> "slice of a company";
            case "company" -> "business";
            case "market" -> "buy/sell square";
            case "buy" -> "spend cash for slices";
            case "sell" -> "swap slices for cash";
            case "ask" -> "buy price";
            case "qty", "quantity" -> "how many you own";
            case "gain" -> "up vs what you paid";
            case "loss" -> "down vs what you paid";
            case "pnl" -> "up/down in money";
            case "diversify" -> "spread across jars";
            case "chart" -> "price over time drawing";
            case "volatility" -> "how much it wiggles";
            case "limit" -> "price gate plan";
            case "stop-loss" -> "auto-sell safety line";
            case "watchlist" -> "scout notepad";
            case "option" -> "direction ticket";
            case "concentration" -> "too much in one jar";
            case "risk-adjusted" -> "gain vs bumps";
            case "symbol" -> "short name";
            case "paper" -> "practice money";
            default -> key;
        };
    }

    public static String jargon(String key) {
        if (key == null) return "";
        String k = key.toLowerCase();
        String plain = plainLabel(k);
        String formal = switch (k) {
            case "pnl" -> "P&L (Profit & Loss)";
            case "qty" -> "Qty (quantity)";
            case "stop-loss" -> "Stop-loss";
            case "risk-adjusted" -> "Risk-adjusted return";
            default -> Character.toUpperCase(k.charAt(0)) + k.substring(1);
        };
        String def = switch (k) {
            case "ask" -> "Ask = the price you typically pay when buying.";
            case "bid" -> "Bid = price side when selling shares back.";
            case "qty", "quantity" -> "Qty = how many shares you own of that symbol.";
            case "deposit" -> "Deposit = add practice cash to your vault.";
            case "withdraw" -> "Withdraw = take practice cash out of the vault.";
            case "buy" -> "Buy = spend cash to get shares.";
            case "sell" -> "Sell = give shares back for cash.";
            case "share" -> "Share = a tiny piece of ownership in a company.";
            case "market" -> "Market = where buyers and sellers meet to trade.";
            case "balance" -> "Balance = cash currently in your vault.";
            case "gain" -> "Gain = value above what you paid.";
            case "loss" -> "Loss = value below what you paid.";
            case "pnl" -> "P&L = profit and loss — up/down in money terms.";
            case "diversify" -> "Diversify = spread money across more than one holding.";
            case "chart" -> "Chart = price drawn across time.";
            case "volatility" -> "Volatility = how much price wiggles.";
            case "limit" -> "Limit order = only trade near a price you chose.";
            case "stop-loss" -> "Stop-loss = auto-sell if price falls to your line.";
            case "watchlist" -> "Watchlist = symbols you track without buying.";
            case "option" -> "Option = a contract/ticket about price direction.";
            case "concentration" -> "Concentration risk = too much of the bag in one place.";
            case "risk-adjusted" -> "Risk-adjusted return = gain judged against the bumps taken.";
            case "paper" -> "Paper trading = practice with pretend money.";
            case "symbol" -> "Symbol = short ticker name (like FINN).";
            default -> plain;
        };
        return formal + "\n\nPlain: " + plain + "\n\n" + def;
    }

    public static int unlockUnitFor(String key) {
        if (key == null) return 0;
        return TERM_UNLOCK.getOrDefault(key.toLowerCase(), 0);
    }

    /** Formal word only if learner reached the term's unit; else plain label. */
    public static String displayFor(Trader t, String key) {
        int need = unlockUnitFor(key);
        if (t != null && t.getLearnerUnit() >= need) {
            return switch (key.toLowerCase()) {
                case "qty" -> "Qty";
                case "pnl" -> "P&L";
                case "stop-loss" -> "Stop-loss";
                default -> Character.toUpperCase(key.charAt(0)) + key.substring(1);
            };
        }
        return plainLabel(key);
    }

    private VaultTrail() {}
}
