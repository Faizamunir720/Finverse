package com.mycompany.finverse.ui;

import com.mycompany.finverse.dao.GamificationDao;
import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.model.Transaction;
import com.mycompany.finverse.model.VaultTrail;
import com.mycompany.finverse.service.CoinSkinService;
import com.mycompany.finverse.service.CoinSkinService.Skin;
import com.mycompany.finverse.service.TradingService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class WalletPanel extends JPanel {
    private final TradingService trading = new TradingService();
    private final GamificationDao badges = new GamificationDao();
    private final Runnable onBalanceChanged;
    private Trader trader;
    private final JLabel balanceLabel = new JLabel();
    private final CoinJarWidget jar = new CoinJarWidget();
    private final JButton depositBtn;
    private final JButton withdrawBtn;
    private final JButton transferBtn;
    private final JComboBox<String> skinBox = new JComboBox<>();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Date", "Type", "Amount", "Balance After"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public WalletPanel(Trader trader, Runnable onBalanceChanged) {
        this.trader = trader;
        this.onBalanceChanged = onBalanceChanged;
        setLayout(new BorderLayout(16, 12));
        setOpaque(false);
        UiTheme.pad(this);

        balanceLabel.setFont(FinverseTheme.vt(20));
        balanceLabel.setForeground(FinverseTheme.TEXT_PRIMARY);

        JPanel jarCol = new JPanel(new BorderLayout(6, 6));
        jarCol.setOpaque(false);
        jar.setPreferredSize(new java.awt.Dimension(200, 220));
        jarCol.add(jar, BorderLayout.CENTER);
        jarCol.add(balanceLabel, BorderLayout.SOUTH);

        JPanel skins = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        skins.setOpaque(false);
        skins.add(UiTheme.muted("Coin look"));
        skinBox.setFont(FinverseTheme.vt(16));
        skins.add(skinBox);
        skinBox.addActionListener(e -> applySkinChoice());

        JPanel titleBlock = new JPanel(new BorderLayout());
        titleBlock.setOpaque(false);
        JLabel title = UiTheme.title("Wallet");
        JPanel jargon = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        jargon.setOpaque(false);
        jargon.add(new JargonChip("balance"));
        jargon.add(new JargonChip("deposit"));
        jargon.add(new JargonChip("withdraw"));
        JLabel hint = UiTheme.muted("Tap the jar · deposit to fill · withdraw to empty");
        titleBlock.add(title, BorderLayout.NORTH);
        titleBlock.add(jargon, BorderLayout.CENTER);
        JPanel southHints = new JPanel(new BorderLayout());
        southHints.setOpaque(false);
        southHints.add(skins, BorderLayout.NORTH);
        southHints.add(hint, BorderLayout.SOUTH);
        titleBlock.add(southHints, BorderLayout.SOUTH);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        actions.setOpaque(false);
        depositBtn = PixelButton.gainButton(VaultTrail.displayFor(trader, "deposit"));
        withdrawBtn = PixelButton.lossButton(VaultTrail.displayFor(trader, "withdraw"));
        transferBtn = PixelButton.goldButton("Transfer");
        depositBtn.addActionListener(e -> moneyDialog(true));
        withdrawBtn.addActionListener(e -> moneyDialog(false));
        transferBtn.addActionListener(e -> transferDialog());
        actions.add(depositBtn);
        actions.add(withdrawBtn);
        actions.add(transferBtn);

        // Scene stage: title + jar as one playground card (mockup: prop + particles, not empty white)
        JPanel stageInner = new JPanel(new BorderLayout(16, 8));
        stageInner.setOpaque(false);
        stageInner.add(titleBlock, BorderLayout.CENTER);
        stageInner.add(jarCol, BorderLayout.EAST);
        stageInner.add(actions, BorderLayout.SOUTH);

        JTable table = new JTable(model);
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.setOpaque(false);

        add(new PanelChrome(stageInner), BorderLayout.NORTH);
        add(new PanelChrome(new JScrollPane(table)), BorderLayout.CENTER);
        reloadSkins();
        refreshBalance();
        reloadHistory();
    }

    public void setTrader(Trader t) {
        this.trader = t;
        reloadSkins();
        refreshBalance();
        reloadHistory();
    }

    /** Coach spotlight target after Vault unit 1. */
    public JComponent coachDepositButton() {
        return depositBtn;
    }

    /** Call after a losing trade for dull-coin feedback (visual only). */
    public void flashLossVisual() {
        jar.playLossDull();
    }

    private void reloadSkins() {
        skinBox.removeAllItems();
        Set<String> codes = new HashSet<>();
        try {
            codes.addAll(badges.userBadgeCodes(trader.getId()));
        } catch (Exception ignored) {
        }
        Skin selected = CoinSkinService.selected(trader.getId());
        for (var e : CoinSkinService.catalog().entrySet()) {
            if (CoinSkinService.unlocked(trader.getId(), e.getKey(), codes)) {
                skinBox.addItem(e.getKey().name() + " — " + e.getValue());
            }
        }
        for (int i = 0; i < skinBox.getItemCount(); i++) {
            if (skinBox.getItemAt(i).startsWith(selected.name())) {
                skinBox.setSelectedIndex(i);
                break;
            }
        }
        jar.setSkin(selected);
    }

    private void applySkinChoice() {
        String item = (String) skinBox.getSelectedItem();
        if (item == null) return;
        String name = item.split(" — ")[0].trim();
        try {
            Skin s = Skin.valueOf(name);
            CoinSkinService.select(trader.getId(), s);
            jar.setSkin(s);
        } catch (Exception ignored) {
        }
    }

    private void refreshBalance() {
        balanceLabel.setText("$" + trader.getBalance().setScale(2) + " cash");
        jar.setBalanceVisual(trader.getBalance());
        jar.setSkin(CoinSkinService.selected(trader.getId()));
    }

    private void reloadHistory() {
        model.setRowCount(0);
        try {
            List<Transaction> txs = trading.history(trader.getId());
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            for (Transaction t : txs) {
                model.addRow(new Object[]{
                        t.getCreatedAt().format(fmt),
                        t.getType().name(),
                        "$" + t.getAmount().setScale(2),
                        "$" + t.getBalanceAfter().setScale(2)
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void moneyDialog(boolean deposit) {
        String title = deposit ? VaultTrail.displayFor(trader, "deposit")
                : VaultTrail.displayFor(trader, "withdraw");
        String s = JOptionPane.showInputDialog(this, "Amount:", title, JOptionPane.PLAIN_MESSAGE);
        if (s == null || s.isBlank()) return;
        try {
            BigDecimal amount = new BigDecimal(s.trim());
            if (deposit) {
                trading.deposit(trader, amount);
                jar.playDeposit();
                com.mycompany.finverse.audio.SoundManager.get()
                        .play(com.mycompany.finverse.audio.SoundManager.DEPOSIT);
            } else {
                trading.withdraw(trader, amount);
                jar.playWithdraw();
                com.mycompany.finverse.audio.SoundManager.get()
                        .play(com.mycompany.finverse.audio.SoundManager.WITHDRAW);
            }
            trader = trading.refreshTrader(trader.getId());
            refreshBalance();
            reloadHistory();
            onBalanceChanged.run();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void transferDialog() {
        JTextField account = new JTextField();
        JTextField amount = new JTextField();
        Object[] fields = {"Recipient account #", account, "Amount", amount};
        int ok = JOptionPane.showConfirmDialog(this, fields, "Transfer", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;
        try {
            trading.transfer(trader, account.getText().trim(), new BigDecimal(amount.getText().trim()));
            trader = trading.refreshTrader(trader.getId());
            jar.playWithdraw();
            refreshBalance();
            reloadHistory();
            onBalanceChanged.run();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
