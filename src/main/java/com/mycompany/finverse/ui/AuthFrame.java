package com.mycompany.finverse.ui;

import com.mycompany.finverse.exception.FinverseException;
import com.mycompany.finverse.model.Person;
import com.mycompany.finverse.model.Role;
import com.mycompany.finverse.service.AuthService;
import com.mycompany.finverse.util.ConfigLoader;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class AuthFrame extends JFrame {
    private final AuthService authService = new AuthService();
    private final CardLayout cards = new CardLayout();
    private final JPanel cardPanel = new JPanel(cards);
    private Runnable onSuccess;

    public AuthFrame(Runnable onSuccess) {
        this.onSuccess = onSuccess;
        setTitle(ConfigLoader.appTitle());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460, 560);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(UiTheme.headerBar("FINVERSE"), BorderLayout.NORTH);

        cardPanel.setBackground(FinverseTheme.BG_CANVAS);
        cardPanel.add(buildLogin(), "login");
        cardPanel.add(buildSignup(), "signup");
        add(cardPanel, BorderLayout.CENTER);
        cards.show(cardPanel, "login");
    }

    private JPanel buildLogin() {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(FinverseTheme.BG_CANVAS);
        UiTheme.pad(wrap);

        JPanel form = formPanel();
        JTextField email = new JTextField(20);
        JPasswordField pass = new JPasswordField(20);
        addRow(form, 0, "Email", email);
        addRow(form, 1, "Password", pass);

        JButton login = UiTheme.primaryButton("Log in");
        login.addActionListener(e -> {
            try {
                authService.login(email.getText(), new String(pass.getPassword()));
                dispose();
                onSuccess.run();
            } catch (FinverseException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Login", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton toSignup = new JButton("New here? Create an account");
        toSignup.setBorderPainted(false);
        toSignup.setContentAreaFilled(false);
        toSignup.setForeground(FinverseTheme.BRAND_POP);
        toSignup.addActionListener(e -> cards.show(cardPanel, "signup"));

        JPanel south = new JPanel();
        south.setOpaque(false);
        south.setLayout(new BoxLayout(south, BoxLayout.Y_AXIS));
        login.setAlignmentX(CENTER_ALIGNMENT);
        toSignup.setAlignmentX(CENTER_ALIGNMENT);
        south.add(login);
        south.add(Box.createVerticalStrut(10));
        south.add(toSignup);

        wrap.add(UiTheme.title("Welcome back"), BorderLayout.NORTH);
        wrap.add(form, BorderLayout.CENTER);
        wrap.add(south, BorderLayout.SOUTH);
        return wrap;
    }

    private JPanel buildSignup() {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(FinverseTheme.BG_CANVAS);
        UiTheme.pad(wrap);

        JPanel form = formPanel();
        JTextField name = new JTextField(20);
        JTextField email = new JTextField(20);
        JPasswordField pass = new JPasswordField(20);
        JTextField balance = new JTextField("10000", 20);

        addRow(form, 0, "Name", name);
        addRow(form, 1, "Email", email);
        addRow(form, 2, "Password", pass);
        addRow(form, 3, "Start cash", balance);

        JLabel roleNote = new JLabel("Accounts are learner (Trader) only. Admin is invite/seed only.");
        roleNote.setFont(FinverseTheme.vt(14));
        roleNote.setForeground(FinverseTheme.TEXT_SECONDARY);
        GridBagConstraints noteGc = new GridBagConstraints();
        noteGc.gridx = 0;
        noteGc.gridy = 4;
        noteGc.gridwidth = 2;
        noteGc.anchor = GridBagConstraints.WEST;
        noteGc.insets = new Insets(4, 4, 4, 4);
        form.add(roleNote, noteGc);

        JButton signup = UiTheme.primaryButton("Create account");
        signup.addActionListener(e -> {
            try {
                BigDecimal bal = new BigDecimal(balance.getText().trim());
                if (bal.compareTo(BigDecimal.ZERO) <= 0 || bal.compareTo(new BigDecimal("100000")) > 0) {
                    throw new FinverseException("Start cash must be between $1 and $100,000.");
                }
                authService.signup(name.getText(), email.getText(),
                        new String(pass.getPassword()), Role.TRADER, bal);
                dispose();
                onSuccess.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Signup", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton toLogin = new JButton("Already have an account? Log in");
        toLogin.setBorderPainted(false);
        toLogin.setContentAreaFilled(false);
        toLogin.setForeground(FinverseTheme.BRAND_POP);
        toLogin.addActionListener(e -> cards.show(cardPanel, "login"));

        JPanel south = new JPanel();
        south.setOpaque(false);
        south.setLayout(new BoxLayout(south, BoxLayout.Y_AXIS));
        signup.setAlignmentX(CENTER_ALIGNMENT);
        toLogin.setAlignmentX(CENTER_ALIGNMENT);
        south.add(signup);
        south.add(Box.createVerticalStrut(10));
        south.add(toLogin);

        wrap.add(UiTheme.title("Create Finverse account"), BorderLayout.NORTH);
        wrap.add(form, BorderLayout.CENTER);
        wrap.add(south, BorderLayout.SOUTH);
        return wrap;
    }

    private JPanel formPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        return form;
    }

    private void addRow(JPanel form, int row, String label, JComponent field) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 4, 8, 4);
        gbc.gridx = 0; gbc.gridy = row; gbc.anchor = GridBagConstraints.WEST;
        JLabel l = new JLabel(label);
        l.setForeground(ConfigLoader.SEED_BROWN);
        form.add(l, gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1;
        form.add(field, gbc);
    }
}
