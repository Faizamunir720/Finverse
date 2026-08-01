package com.mycompany.finverse.ui;

import com.mycompany.finverse.service.LeaderboardService;
import java.awt.GridLayout;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class LeaderboardPanel extends JPanel {
    private final LeaderboardService service=new LeaderboardService();
    private final DefaultTableModel risk=new DefaultTableModel(new String[]{"Trader","Risk-adjusted score"},0){public boolean isCellEditable(int r,int c){return false;}};
    private final DefaultTableModel discipline=new DefaultTableModel(new String[]{"Trader","Discipline score"},0){public boolean isCellEditable(int r,int c){return false;}};
    public LeaderboardPanel(){setLayout(new GridLayout(1,2,12,0));setOpaque(false);UiTheme.pad(this);add(new PanelChrome(wrap("RISK-ADJUSTED",risk)));add(new PanelChrome(wrap("MOST DISCIPLINED",discipline)));reload();}
    private JPanel wrap(String title,DefaultTableModel model){JPanel p=new JPanel(new java.awt.BorderLayout());p.setOpaque(false);p.add(UiTheme.title(title),java.awt.BorderLayout.NORTH);p.add(new JScrollPane(new JTable(model)),java.awt.BorderLayout.CENTER);return p;}
    public final void reload(){risk.setRowCount(0);discipline.setRowCount(0);try{for(LeaderboardService.Entry e:service.rankings()){risk.addRow(new Object[]{e.name(),e.score().setScale(3,java.math.RoundingMode.HALF_UP)});discipline.addRow(new Object[]{e.name(),e.discipline()});}}catch(Exception e){risk.addRow(new Object[]{"Unavailable",e.getMessage()});}}
}
