package com.mycompany.f1_oop_project;

import javax.swing.*;
import java.awt.*;

/**
 * Main entry point — Finverse FinTech System (Swing GUI).
 */
public class F1_OOP_Project {
    private static Signup signUp;
    private static Login logIn;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(F1_OOP_Project::createAndShowMainMenu);
    }

    private static void createAndShowMainMenu() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        JFrame frame = new JFrame("Finverse — FinTech System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(640, 480);
        frame.setLayout(new BorderLayout());
        frame.setLocationRelativeTo(null);

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(new Color(45, 140, 190));
        titlePanel.setBorder(BorderFactory.createEmptyBorder(18, 10, 18, 10));
        JLabel brandLabel = new JLabel("FINVERSE", SwingConstants.CENTER);
        brandLabel.setForeground(Color.WHITE);
        brandLabel.setFont(new Font("Verdana", Font.BOLD, 28));
        JLabel titleLabel = new JLabel("Financial Management & Stock Trading", SwingConstants.CENTER);
        titleLabel.setForeground(new Color(230, 240, 255));
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titlePanel.add(brandLabel, BorderLayout.CENTER);
        titlePanel.add(titleLabel, BorderLayout.SOUTH);

        JPanel buttonPanel = new JPanel(new GridLayout(3, 2, 16, 16));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(24, 50, 24, 50));
        buttonPanel.setBackground(Color.WHITE);

        JButton signUpAdminButton = createStyledButton("Sign Up As Admin", new Color(0, 102, 204));
        signUpAdminButton.addActionListener(e -> {
            signUp = new Signup(2);
            signUp.signupWithGUI(frame);
        });

        JButton logInAdminButton = createStyledButton("Login As Admin", new Color(0, 153, 76));
        logInAdminButton.addActionListener(e -> {
            logIn = new Login(2);
            logIn.loginWithGUI(frame);
        });

        JButton signUpUserButton = createStyledButton("Sign Up As User", new Color(204, 102, 0));
        signUpUserButton.addActionListener(e -> {
            signUp = new Signup(1);
            signUp.signupWithGUI(frame);
        });

        JButton logInUserButton = createStyledButton("Login As User", new Color(153, 0, 204));
        logInUserButton.addActionListener(e -> {
            logIn = new Login(1);
            logIn.loginWithGUI(frame);
        });

        JButton addStocksButton = createStyledButton("Add Stocks (Quick)", new Color(128, 0, 128));
        addStocksButton.addActionListener(e -> new AddStocksGUI().showAddStocksGUI(frame));

        JButton aboutButton = createStyledButton("About Finverse", new Color(70, 70, 70));
        aboutButton.addActionListener(e -> JOptionPane.showMessageDialog(frame,
                "Finverse OOP Final Project\n"
                        + "Features: Admin/User roles, banking, stock trading,\n"
                        + "multithreading, serialization, and Swing GUI.\n\n"
                        + "OOP: Inheritance, Interfaces, Generics, Polymorphism,\n"
                        + "Encapsulation, Custom Exceptions.",
                "About", JOptionPane.INFORMATION_MESSAGE));

        buttonPanel.add(signUpAdminButton);
        buttonPanel.add(logInAdminButton);
        buttonPanel.add(signUpUserButton);
        buttonPanel.add(logInUserButton);
        buttonPanel.add(addStocksButton);
        buttonPanel.add(aboutButton);

        JButton exitButton = createStyledButton("Exit", new Color(200, 50, 50));
        exitButton.setPreferredSize(new Dimension(200, 44));
        exitButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(frame, "Exiting... Goodbye!");
            System.exit(0);
        });

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(45, 140, 190));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        bottomPanel.add(exitButton);

        frame.add(titlePanel, BorderLayout.NORTH);
        frame.add(buttonPanel, BorderLayout.CENTER);
        frame.add(bottomPanel, BorderLayout.SOUTH);
        frame.setVisible(true);
    }

    private static JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setMargin(new Insets(10, 16, 10, 16));
        button.setBorder(new RoundedBorder(14));
        return button;
    }
}
