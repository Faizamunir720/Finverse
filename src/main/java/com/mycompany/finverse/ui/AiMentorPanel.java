package com.mycompany.finverse.ui;

import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.service.AiMentorService;
import com.mycompany.finverse.util.ConfigLoader;
import java.awt.BorderLayout;
import javax.swing.*;

public class AiMentorPanel extends JPanel {
    private final AiMentorService mentor = new AiMentorService();
    private Trader trader;
    private final JTextArea chat = new JTextArea();
    private final JTextField input = new JTextField();
    private final JPanel center = new JPanel(new BorderLayout());

    public AiMentorPanel(Trader trader) {
        this.trader = trader;
        setLayout(new BorderLayout(10, 10));
        setBackground(FinverseTheme.BG_CANVAS);
        UiTheme.pad(this);

        chat.setEditable(false);
        chat.setLineWrap(true);
        chat.setWrapStyleWord(true);
        chat.setBackground(FinverseTheme.BG_PANEL);
        chat.setForeground(FinverseTheme.TEXT_PRIMARY);

        JButton ask = PixelButton.primaryButton("Ask");
        ask.addActionListener(e -> askMentor());
        input.addActionListener(e -> askMentor());

        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        bottom.setOpaque(false);
        bottom.add(UiTheme.muted("Educational simulation only — not financial advice"), BorderLayout.NORTH);
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.add(input, BorderLayout.CENTER);
        row.add(ask, BorderLayout.EAST);
        bottom.add(row, BorderLayout.CENTER);

        center.setOpaque(false);
        JPanel mentorHead = new JPanel(new BorderLayout(8, 0));
        mentorHead.setOpaque(false);
        AnimatedFinnStage mentorFinn = new AnimatedFinnStage(64, true);
        mentorFinn.setPreferredSize(new java.awt.Dimension(80, 72));
        JLabel title = UiTheme.title("AI Mentor (local Ollama)");
        mentorHead.add(mentorFinn, BorderLayout.WEST);
        mentorHead.add(title, BorderLayout.CENTER);
        add(mentorHead, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        refreshAvailability();
    }

    public void setTrader(Trader t) { this.trader = t; }

    public void refreshAvailability() {
        center.removeAll();
        if (!mentor.isAvailable()) {
            JTextArea help = new JTextArea(
                    "Ollama is not running.\n\n"
                            + "1. Install from https://ollama.com\n"
                            + "2. Run: ollama pull " + ConfigLoader.ollamaModel() + "\n"
                            + "3. Come back here and ask a question.\n\n"
                            + "Until then, Trade / Wallet / Analytics still work offline.");
            help.setEditable(false);
            help.setOpaque(false);
            help.setForeground(FinverseTheme.TEXT_SECONDARY);
            center.add(help, BorderLayout.CENTER);
        } else {
            center.add(new JScrollPane(chat), BorderLayout.CENTER);
            if (chat.getText().isBlank()) {
                chat.append("Mentor: Hi — ask me about your portfolio concentration, recent trades, or risk.\n");
            }
        }
        center.revalidate();
        center.repaint();
    }

    private void askMentor() {
        refreshAvailability();
        if (!mentor.isAvailable()) return;
        String q = input.getText().trim();
        if (q.isEmpty()) q = "What stands out about my portfolio?";
        chat.append("\nYou: " + q + "\n");
        input.setText("");
        chat.append("Mentor: thinking...\n");
        String question = q;
        new SwingWorker<String, Void>() {
            @Override protected String doInBackground() throws Exception {
                return mentor.ask(trader, question);
            }
            @Override protected void done() {
                try {
                    String ans = get();
                    // replace last thinking line simply by appending answer
                    chat.append("Mentor: " + ans + "\n");
                } catch (Exception e) {
                    chat.append("Mentor: " + e.getCause().getMessage() + "\n");
                }
            }
        }.execute();
    }
}
