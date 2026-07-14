package com.mycompany.f1_oop_project;

import javax.swing.*;
import java.awt.*;

/**
 * GUI signup for User (role=1) or Admin (role=2).
 */
public class Signup extends CommonCalls {
    private final int role;

    public Signup(int role) {
        this.role = role;
    }

    public void signupWithGUI(JFrame parentFrame) {
        JDialog signupDialog = new JDialog(parentFrame,
                role == 1 ? "User Signup — Finverse" : "Admin Signup — Finverse", true);
        signupDialog.setSize(450, 520);
        signupDialog.setLayout(new BorderLayout());

        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(45, 140, 190));
        JLabel titleLabel = new JLabel("Create Finverse Account");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Verdana", Font.BOLD, 20));
        titlePanel.add(titleLabel);
        signupDialog.add(titlePanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 16, 8, 16);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField nameField = new JTextField(20);
        JTextField emailField = new JTextField(20);
        JPasswordField passwordField = new JPasswordField(20);
        JTextField balanceField = new JTextField(20);

        JRadioButton maleButton = new JRadioButton("Male");
        JRadioButton femaleButton = new JRadioButton("Female");
        JRadioButton otherButton = new JRadioButton("Rather not say");
        ButtonGroup genderGroup = new ButtonGroup();
        genderGroup.add(maleButton);
        genderGroup.add(femaleButton);
        genderGroup.add(otherButton);
        JPanel genderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        genderPanel.setOpaque(false);
        genderPanel.add(maleButton);
        genderPanel.add(femaleButton);
        genderPanel.add(otherButton);

        int row = 0;
        addRow(formPanel, gbc, row++, "Name:", nameField);
        addRow(formPanel, gbc, row++, "Email:", emailField);
        addRow(formPanel, gbc, row++, "Password:", passwordField);
        gbc.gridx = 0; gbc.gridy = row; formPanel.add(new JLabel("Gender:"), gbc);
        gbc.gridx = 1; formPanel.add(genderPanel, gbc);
        row++;
        if (role == 1) {
            addRow(formPanel, gbc, row++, "Initial Balance:", balanceField);
        }

        JButton signupButton = new JButton("Signup");
        JButton cancelButton = new JButton("Cancel");
        signupButton.setBackground(new Color(45, 140, 190));
        signupButton.setForeground(Color.WHITE);
        signupButton.setBorder(new RoundedBorder(12));
        cancelButton.setBorder(new RoundedBorder(12));

        gbc.gridx = 0; gbc.gridy = row; formPanel.add(signupButton, gbc);
        gbc.gridx = 1; formPanel.add(cancelButton, gbc);
        signupDialog.add(formPanel, BorderLayout.CENTER);

        signupButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());
            String gender = maleButton.isSelected() ? "Male"
                    : femaleButton.isSelected() ? "Female" : "Rather not say";

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(signupDialog, "Please fill in all required fields.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!email.contains("@") || !email.contains(".")) {
                JOptionPane.showMessageDialog(signupDialog, "Please enter a valid email address.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (password.length() < 4) {
                JOptionPane.showMessageDialog(signupDialog, "Password must be at least 4 characters.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (emailAlreadyUsed(email)) {
                JOptionPane.showMessageDialog(signupDialog, "An account with this email already exists.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (role == 1) {
                try {
                    double balance = Double.parseDouble(balanceField.getText().trim());
                    if (balance < 0) {
                        throw new NumberFormatException("negative");
                    }
                    UserAccountInfo user = new UserAccountInfo(name, email, password, balance, gender);
                    userHandler.saveData(user);
                    JOptionPane.showMessageDialog(signupDialog, "User account created successfully.");
                    signupDialog.dispose();
                    userMenu.displayMenuWithGui(user);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(signupDialog,
                            "Invalid balance. Please enter a valid non-negative number.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                Admin admin = new Admin(name, email, password, gender);
                adminHandler.saveData(admin);
                JOptionPane.showMessageDialog(signupDialog, "Admin account created successfully.");
                signupDialog.dispose();
                adminMenu.displayMenuWithGui(admin);
            }
        });

        cancelButton.addActionListener(e -> signupDialog.dispose());
        signupDialog.setLocationRelativeTo(parentFrame);
        signupDialog.setVisible(true);
    }

    private boolean emailAlreadyUsed(String email) {
        if (role == 1) {
            return userHandler.loadAllData().stream()
                    .anyMatch(u -> u.getEmail().equalsIgnoreCase(email));
        }
        return adminHandler.loadAllData().stream()
                .anyMatch(a -> a.getEmail().equalsIgnoreCase(email));
    }

    private static void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        panel.add(field, gbc);
    }
}
