package com.mycompany.f1_oop_project;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Admin role: overview of all users, balances, and reports.
 */
public class Admin extends PersonInfo implements Serializable, UniqueID {
    private static final long serialVersionUID = 3L;

    private String adminID;
    private String gender;
    private List<UserAccountInfo> user;

    public Admin(String name, String email, String password, String gender) {
        super(name, email, password);
        this.user = new ArrayList<>();
        this.gender = gender;
        this.adminID = generateUniqueID();
    }

    public String getAdminID() {
        return adminID;
    }

    public void setAdminID(String adminID) {
        this.adminID = adminID;
    }

    public String getGender() {
        return gender;
    }

    public List<UserAccountInfo> fetchAllUsers() throws CustomException {
        user = userHandler.loadAllData();
        if (user.isEmpty()) {
            throw new CustomException("No users found to display.");
        }
        return user;
    }

    public String DisplayAllUsers() {
        StringBuilder s = new StringBuilder();
        try {
            fetchAllUsers();
            s.append("User Details:\n");
            for (UserAccountInfo userInfo : user) {
                s.append(userInfo.displayAccountInfo());
                s.append("\n----------------------------------------------\n");
            }
        } catch (CustomException e) {
            s.append("Error: ").append(e.getMessage());
        }
        return s.toString();
    }

    public UserAccountInfo searchUserByAccountNumber(String accountNumber) throws CustomException {
        fetchAllUsers();
        for (UserAccountInfo userInfo : user) {
            if (userInfo.getAccountNumber().equalsIgnoreCase(accountNumber)) {
                return userInfo;
            }
        }
        throw new CustomException("User with account number " + accountNumber + " not found.");
    }

    public double displayTotalBalance() {
        double totalBalance = 0;
        try {
            fetchAllUsers();
            for (UserAccountInfo userInfo : user) {
                totalBalance += userInfo.getBalance();
            }
        } catch (CustomException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return totalBalance;
    }

    public String generateAccountSummary() {
        StringBuilder summary = new StringBuilder();
        try {
            fetchAllUsers();
            summary.append("Account Summary Report\n");
            summary.append("=================================\n");
            for (UserAccountInfo userInfo : user) {
                summary.append(userInfo.getName())
                        .append(" (").append(userInfo.getAccountNumber()).append(")")
                        .append(" - $").append(String.format("%.2f", userInfo.getBalance()))
                        .append("\n");
            }
            summary.append("=================================\n");
            summary.append("Total Users: ").append(user.size()).append("\n");
            summary.append("Total Balance: $").append(String.format("%.2f", displayTotalBalance())).append("\n");
        } catch (CustomException e) {
            summary.append("Error: ").append(e.getMessage());
        }
        return summary.toString();
    }

    @Override
    public String generateUniqueID() {
        String newID;
        do {
            newID = "ADM" + ((int) (Math.random() * 10000));
        } while (adminHandler.getExistingIDs().contains(newID));
        return newID;
    }

    public void displayAdminInfo() {
        System.out.println("Admin Name: " + getName());
        System.out.println("Admin ID: " + adminID);
        System.out.println("Email: " + getEmail());
    }
}
