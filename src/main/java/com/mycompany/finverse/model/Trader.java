package com.mycompany.finverse.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Trader account with cash, XP progression, and idle-cash interest rate. */
public class Trader extends Person {
    private BigDecimal balance = BigDecimal.ZERO;
    private int xp;
    private int level = 1;
    private BigDecimal idleCashRate = new BigDecimal("0.0001"); // daily
    private int checkinStreak;
    private LocalDate lastCheckinDate;
    private boolean firstStopLossPlaced;
    private int stopLossFills;
    private int distinctDividendStocks;
    /** Highest Vault Trail unit completed (0 = none yet). */
    private int learnerUnit;
    private boolean onboardingDone;
    private int dailyGoalMin = 5;
    private String learnGoal = "curious";
    private String learnFear = "jargon";

    public Trader() {
        setRole(Role.TRADER);
    }

    public Trader(String name, String email, String passwordHash, BigDecimal balance) {
        super(name, email, passwordHash, Role.TRADER);
        this.balance = balance != null ? balance : BigDecimal.ZERO;
    }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
    public int getXp() { return xp; }
    public void setXp(int xp) { this.xp = xp; }
    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }
    public BigDecimal getIdleCashRate() { return idleCashRate; }
    public void setIdleCashRate(BigDecimal idleCashRate) { this.idleCashRate = idleCashRate; }
    public int getCheckinStreak() { return checkinStreak; }
    public void setCheckinStreak(int checkinStreak) { this.checkinStreak = checkinStreak; }
    public LocalDate getLastCheckinDate() { return lastCheckinDate; }
    public void setLastCheckinDate(LocalDate lastCheckinDate) { this.lastCheckinDate = lastCheckinDate; }
    public boolean isFirstStopLossPlaced() { return firstStopLossPlaced; }
    public void setFirstStopLossPlaced(boolean firstStopLossPlaced) { this.firstStopLossPlaced = firstStopLossPlaced; }
    public int getStopLossFills() { return stopLossFills; }
    public void setStopLossFills(int stopLossFills) { this.stopLossFills = stopLossFills; }
    public int getDistinctDividendStocks() { return distinctDividendStocks; }
    public void setDistinctDividendStocks(int distinctDividendStocks) { this.distinctDividendStocks = distinctDividendStocks; }
    public int getLearnerUnit() { return learnerUnit; }
    public void setLearnerUnit(int learnerUnit) { this.learnerUnit = learnerUnit; }
    public boolean isOnboardingDone() { return onboardingDone; }
    public void setOnboardingDone(boolean onboardingDone) { this.onboardingDone = onboardingDone; }
    public int getDailyGoalMin() { return dailyGoalMin; }
    public void setDailyGoalMin(int dailyGoalMin) { this.dailyGoalMin = dailyGoalMin; }
    public String getLearnGoal() { return learnGoal; }
    public void setLearnGoal(String learnGoal) { this.learnGoal = learnGoal; }
    public String getLearnFear() { return learnFear; }
    public void setLearnFear(String learnFear) { this.learnFear = learnFear; }

    /** Wallet after unit 1. */
    public boolean canUseWallet() { return learnerUnit >= 1; }
    /** Trade Gym after unit 4 (first share). */
    public boolean canUseTrade() { return learnerUnit >= 4; }
    /** Charts after unit 7. */
    public boolean canUseAnalytics() { return learnerUnit >= 7; }
    /** Orders after unit 9 (plan before panic). */
    public boolean canUseOrders() { return learnerUnit >= 9; }
    /** Watchlist after unit 10. */
    public boolean canUseWatchlist() { return learnerUnit >= 10; }
    /** Options after unit 11. */
    public boolean canUseOptions() { return learnerUnit >= 11; }

    public String getRankTitle() {
        return LevelLadder.nameForLevel(level);
    }
}
