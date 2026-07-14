package com.mycompany.f1_oop_project;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * User bank account with deposit/withdraw/transfer and stock portfolio.
 */
public class UserAccountInfo extends PersonInfo implements Serializable, UniqueID {
    private static final long serialVersionUID = 2L;

    private String accountNumber;
    private double balance;
    private String gender;
    private Map<Stock, Integer> stockMap;

    public UserAccountInfo(String name, String email, String password, double balance, String gender) {
        super(name, email, password);
        this.balance = balance;
        this.accountNumber = generateUniqueID();
        this.gender = gender;
        this.stockMap = new HashMap<>();
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getGender() {
        return gender;
    }

    public Map<Stock, Integer> getStockMap() {
        return stockMap;
    }

    @Override
    public String generateUniqueID() {
        String newAccountNumber;
        Random random = new Random();
        do {
            newAccountNumber = Integer.toHexString(random.nextInt(0xFFFFFFF));
            newAccountNumber = String.format("%7s", newAccountNumber).replace(' ', '0');
        } while (userHandler.getExistingIDs().contains(newAccountNumber.toUpperCase()));
        return newAccountNumber.toUpperCase();
    }

    public String displayAccountInfo() {
        return "| Account Holder: " + getName() + "      |"
                + "\n| Email: " + getEmail() + " |"
                + "\n| Account Number: " + accountNumber + " |"
                + "\n| Balance: $" + String.format("%.2f", balance) + "       |"
                + "\n| Gender: " + gender + " |";
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            System.out.println("Deposit amount must be positive.");
            return;
        }
        setBalance(getBalance() + amount);
        userHandler.updateData(this, getAccountNumber());
        System.out.println("Deposited: $" + amount);
    }

    public boolean withdraw(double amount) {
        if (amount <= 0) {
            System.out.println("Withdraw amount must be positive.");
            return false;
        }
        if (amount <= getBalance()) {
            setBalance(getBalance() - amount);
            userHandler.updateData(this, getAccountNumber());
            System.out.println("Withdrew: $" + amount);
            return true;
        }
        System.out.println("Insufficient balance.");
        return false;
    }

    public String buyStock(Stock stock, int quantity) {
        if (quantity <= 0) {
            return "Invalid quantity.";
        }
        double totalPrice = stock.getCurrentPrice() * quantity;
        if (withdraw(totalPrice)) {
            stockMap.put(stock, stockMap.getOrDefault(stock, 0) + quantity);
            userHandler.updateData(this, getAccountNumber());
            return "Successfully bought " + quantity + " shares of " + stock.getStockName()
                    + ". New balance: $" + String.format("%.2f", balance);
        }
        return "Insufficient balance or invalid quantity.";
    }

    public String sellStock(Stock stock, int quantity) {
        if (quantity <= 0) {
            return "Invalid quantity.";
        }
        Integer owned = stockMap.get(stock);
        if (owned == null) {
            // Match by name if key identity differs after reload
            for (Map.Entry<Stock, Integer> entry : stockMap.entrySet()) {
                if (entry.getKey().getStockName().equalsIgnoreCase(stock.getStockName())) {
                    owned = entry.getValue();
                    stock = entry.getKey();
                    break;
                }
            }
        }
        if (owned != null && owned >= quantity) {
            double totalSalePrice = stock.getCurrentPrice() * quantity;
            int remaining = owned - quantity;
            if (remaining == 0) {
                stockMap.remove(stock);
            } else {
                stockMap.put(stock, remaining);
            }
            deposit(totalSalePrice);
            return "Successfully sold " + quantity + " shares of " + stock.getStockName()
                    + ". New balance: $" + String.format("%.2f", balance);
        }
        return "Insufficient shares or invalid quantity.";
    }

    public String displayPortfolio() {
        StringBuilder sb = new StringBuilder();
        sb.append("Portfolio for account: ").append(accountNumber).append("\n");
        sb.append("=================================\n");
        if (stockMap == null || stockMap.isEmpty()) {
            sb.append("No stocks owned yet.\n");
        } else {
            double portfolioValue = 0;
            for (Map.Entry<Stock, Integer> entry : stockMap.entrySet()) {
                Stock s = entry.getKey();
                int qty = entry.getValue();
                double value = s.getCurrentPrice() * qty;
                portfolioValue += value;
                sb.append("Stock: ").append(s.getStockName())
                        .append(" | Qty: ").append(qty)
                        .append(" | Price: $").append(String.format("%.2f", s.getCurrentPrice()))
                        .append(" | Value: $").append(String.format("%.2f", value))
                        .append("\n");
            }
            sb.append("---------------------------------\n");
            sb.append("Portfolio Value: $").append(String.format("%.2f", portfolioValue)).append("\n");
        }
        sb.append("Cash Balance: $").append(String.format("%.2f", balance)).append("\n");
        return sb.toString();
    }
}
