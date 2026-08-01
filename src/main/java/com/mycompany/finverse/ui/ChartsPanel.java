package com.mycompany.finverse.ui;

import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.service.RiskAnalyticsService;
import com.mycompany.finverse.service.TradingService;
import com.mycompany.finverse.util.ConfigLoader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import javax.swing.*;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.data.time.Minute;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;

public class ChartsPanel extends JPanel {
    private final RiskAnalyticsService risk = new RiskAnalyticsService();
    private final TradingService trading = new TradingService();
    private Trader trader;
    private final JPanel charts = new JPanel(new GridLayout(1, 2, 10, 10));
    private final JLabel riskLabel = new JLabel();
    private final JLabel statsLabel = new JLabel();

    public ChartsPanel(Trader trader) {
        this.trader = trader;
        setLayout(new BorderLayout(10, 10));
        setBackground(FinverseTheme.BG_CANVAS);
        UiTheme.pad(this);
        charts.setOpaque(false);

        JPanel south = new JPanel(new GridLayout(2, 1));
        south.setOpaque(false);
        south.add(riskLabel);
        south.add(statsLabel);

        add(UiTheme.title("Analytics"), BorderLayout.NORTH);
        add(charts, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
        reload();
    }

    public void setTrader(Trader t) { this.trader = t; reload(); }

    /** Coach spotlight — the chart area itself. */
    public javax.swing.JComponent coachFocus() {
        return charts;
    }

    public void reload() {
        charts.removeAll();
        try {
            // Line chart
            TimeSeries series = new TimeSeries("Portfolio");
            Map<LocalDateTime, BigDecimal> hist = risk.getPortfolioValueHistory(trader);
            for (var e : hist.entrySet()) {
                LocalDateTime t = e.getKey();
                series.addOrUpdate(new Minute(t.getMinute(), t.getHour(), t.getDayOfMonth(),
                        t.getMonthValue(), t.getYear()), e.getValue().doubleValue());
            }
            JFreeChart line = ChartFactory.createTimeSeriesChart(
                    "Portfolio value", "Time", "Value ($)", new TimeSeriesCollection(series),
                    false, true, false);
            line.setBackgroundPaint(FinverseTheme.BG_PANEL);
            charts.add(new ChartPanel(line));

            // Pie chart
            DefaultPieDataset<String> pieData = new DefaultPieDataset<>();
            for (var e : risk.getAllocationBreakdown(trader).entrySet()) {
                pieData.setValue(e.getKey(), e.getValue());
            }
            JFreeChart pie = ChartFactory.createPieChart("Allocation", pieData, true, true, false);
            pie.setBackgroundPaint(FinverseTheme.BG_PANEL);
            @SuppressWarnings("unchecked")
            PiePlot<String> plot = (PiePlot<String>) pie.getPlot();
            plot.setSectionPaint("CASH", FinverseTheme.ACCENT_GOLD);
            charts.add(new ChartPanel(pie));

            double conc = risk.getConcentrationRisk(trader);
            String label = risk.getConcentrationLabel(trader);
            riskLabel.setText("Concentration risk: " + label);
            riskLabel.setForeground(conc > 50 ? ConfigLoader.BLOOD : ConfigLoader.MOSS_DARK);
            riskLabel.setFont(riskLabel.getFont().deriveFont(16f));

            var stats = risk.getTradeStats(trader);
            statsLabel.setText(String.format(
                    "Trades: %d  |  Buys: %d  |  Sells: %d  |  Unrealized P&L: $%s",
                    stats.totalTrades(), stats.buys(), stats.sells(),
                    stats.totalPnLApprox().setScale(2)));
            statsLabel.setForeground(ConfigLoader.SEED_BROWN);
        } catch (Exception e) {
            charts.add(new JLabel("Analytics unavailable: " + e.getMessage()));
        }
        charts.revalidate();
        charts.repaint();
    }
}
