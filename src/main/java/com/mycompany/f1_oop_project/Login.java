package com.mycompany.f1_oop_project;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * GUI login for User (role=1) or Admin (role=2).
 */
public class Login extends CommonCalls {
    private final int role;

    public Login(int role) {
        this.role = role;
    }

    public void loginWithGUI(JFrame parentFrame) {
        JFrame loginFrame = new JFrame(role == 1 ? "User Login — Finverse" : "Admin Login — Finverse");
        loginFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        loginFrame.setSize(450, 380);
        loginFrame.setLayout(new BorderLayout());
        loginFrame.setLocationRelativeTo(parentFrame);

        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(45, 140, 190));
        JLabel titleLabel = new JLabel("Finverse Login");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Verdana", Font.BOLD, 22));
        titlePanel.add(titleLabel);
        loginFrame.add(titlePanel, BorderLayout.NORTH);

        JPanel loginPanel = new JPanel(new GridBagLayout());
        loginPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel emailLabel = new JLabel("Email:");
        JTextField emailField = new JTextField(20);
        JLabel passwordLabel = new JLabel("Password:");
        JPasswordField passwordField = new JPasswordField(20);
        JButton loginButton = new JButton("Login");
        JButton cancelButton = new JButton("Cancel");

        styleField(emailLabel, emailField);
        styleField(passwordLabel, passwordField);
        styleButton(loginButton, new Color(45, 140, 190));
        styleButton(cancelButton, new Color(150, 150, 150));

        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        loginPanel.add(emailLabel, gbc);
        gbc.gridx = 1; loginPanel.add(emailField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; loginPanel.add(passwordLabel, gbc);
        gbc.gridx = 1; loginPanel.add(passwordField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        loginPanel.add(loginButton, gbc);
        gbc.gridy = 3; loginPanel.add(cancelButton, gbc);
        loginFrame.add(loginPanel, BorderLayout.CENTER);

        loginButton.addActionListener(e -> {
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());
            if (email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(loginFrame, "Please enter email and password.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (role == 1) {
                UserAccountInfo user = findUserByEmailAndPassword(email, password);
                if (user != null) {
                    JOptionPane.showMessageDialog(loginFrame,
                            "Login successful! Welcome, " + user.getName());
                    loginFrame.dispose();
                    userMenu.displayMenuWithGui(user);
                } else {
                    JOptionPane.showMessageDialog(loginFrame, "Invalid credentials.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else if (role == 2) {
                Admin admin = findAdminByEmailAndPassword(email, password);
                if (admin != null) {
                    JOptionPane.showMessageDialog(loginFrame,
                            "Login successful! Welcome, Admin " + admin.getName());
                    loginFrame.dispose();
                    adminMenu.displayMenuWithGui(admin);
                } else {
                    JOptionPane.showMessageDialog(loginFrame, "Invalid credentials.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        cancelButton.addActionListener(e -> loginFrame.dispose());
        loginFrame.setVisible(true);
    }

    private static void styleField(JLabel label, JComponent field) {
        label.setFont(new Font("Arial", Font.BOLD, 14));
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBackground(new Color(245, 245, 245));
    }

    private static void styleButton(JButton button, Color bg) {
        button.setBackground(bg);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBorder(new RoundedBorder(12));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private static UserAccountInfo findUserByEmailAndPassword(String email, String password) {
        List<UserAccountInfo> users = userHandler.loadAllData();
        for (UserAccountInfo user : users) {
            if (user.getEmail().equalsIgnoreCase(email) && user.getPassword().equals(password)) {
                return user;
            }
        }
        return null;
    }

    private static Admin findAdminByEmailAndPassword(String email, String password) {
        List<Admin> admins = adminHandler.loadAllData();
        for (Admin admin : admins) {
            if (admin.getEmail().equalsIgnoreCase(email) && admin.getPassword().equals(password)) {
                return admin;
            }
        }
        return null;
    }
}
