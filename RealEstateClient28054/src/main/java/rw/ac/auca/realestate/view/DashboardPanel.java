package rw.ac.auca.realestate.view;

import rw.ac.auca.realestate.client.CurrentSession;
import rw.ac.auca.realestate.client.UITheme;
import rw.ac.auca.realestate.controller.PropertyController;
import rw.ac.auca.realestate.controller.ValuationController;
import rw.ac.auca.realestate.controller.AgentController;
import rw.ac.auca.realestate.entity.Valuation;
import rw.ac.auca.realestate.entity.Property;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.general.DefaultPieDataset;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Dashboard panel — shown as the default landing page after login.
 * Displays KPI cards and a recent valuations table.
 */
public class DashboardPanel extends JPanel {

    private final PropertyController  propCtrl  = new PropertyController();
    private final ValuationController valCtrl   = new ValuationController();
    private final AgentController     agentCtrl = new AgentController();

    // KPI labels (updated after data loads)
    private JLabel kpiProperties = new JLabel("—");
    private JLabel kpiAgents     = new JLabel("—");
    private JLabel kpiValuations = new JLabel("—");
    private JLabel kpiAvgPrice   = new JLabel("—");

    private DefaultTableModel recentModel;
    private JPanel chartArea;

    public DashboardPanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(UITheme.BG_PAGE);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        add(buildHeader(),     BorderLayout.NORTH);
        add(buildBody(),       BorderLayout.CENTER);

        loadData();
    }

    // ─────────────────────────────────────────────────────────────────────
    //  Header
    // ─────────────────────────────────────────────────────────────────────

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        String greeting = CurrentSession.getInstance().isAdmin()
            ? "Admin Dashboard"
            : "Agent Dashboard — " + CurrentSession.getInstance().getUsername();

        JLabel title = new JLabel(greeting);
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);

        JLabel sub = new JLabel("Rwanda Realty Hub  ·  REMVATS");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(UITheme.TEXT_SECONDARY);

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        left.add(title);
        left.add(Box.createVerticalStrut(4));
        left.add(sub);
        header.add(left, BorderLayout.WEST);

        JButton refreshBtn = UITheme.secondaryButton("↻  Refresh");
        refreshBtn.addActionListener(e -> loadData());
        header.add(refreshBtn, BorderLayout.EAST);
        return header;
    }

    // ─────────────────────────────────────────────────────────────────────
    //  Body
    // ─────────────────────────────────────────────────────────────────────

    private JPanel buildBody() {
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);

        body.add(buildKPIRow());
        body.add(Box.createVerticalStrut(24));
        
        JPanel midSection = new JPanel(new BorderLayout(24, 0));
        midSection.setOpaque(false);
        
        chartArea = new JPanel(new BorderLayout());
        chartArea.setBackground(UITheme.BG_CARD);
        chartArea.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        chartArea.setPreferredSize(new Dimension(380, 0));
        
        midSection.add(chartArea, BorderLayout.WEST);
        midSection.add(buildRecentValuations(), BorderLayout.CENTER);
        
        body.add(midSection);
        return body;
    }

    // ── KPI row ───────────────────────────────────────────────────────────

    private JPanel buildKPIRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, 16, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        row.add(kpiCard("Total Properties",  kpiProperties, UITheme.PRIMARY));
        row.add(kpiCard("Total Agents",      kpiAgents,     UITheme.SUCCESS));
        row.add(kpiCard("Total Valuations",  kpiValuations, UITheme.WARNING));
        row.add(kpiCard("Avg Price (RWF)",   kpiAvgPrice,   UITheme.DANGER));
        return row;
    }

    private JPanel kpiCard(String label, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(UITheme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1),
            BorderFactory.createEmptyBorder(20, 24, 20, 24)
        ));

        valueLabel.setFont(UITheme.FONT_KPI_NUM);
        valueLabel.setForeground(accent);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel nameLbl = new JLabel(label);
        nameLbl.setFont(UITheme.FONT_KPI_LBL);
        nameLbl.setForeground(UITheme.TEXT_SECONDARY);
        nameLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(valueLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(nameLbl);
        return card;
    }

    // ── Recent valuations table ───────────────────────────────────────────

    private JPanel buildRecentValuations() {
        JPanel section = new JPanel(new BorderLayout(0, 10));
        section.setOpaque(false);

        JLabel heading = new JLabel("Recent Valuations");
        heading.setFont(UITheme.FONT_HEADING);
        heading.setForeground(UITheme.TEXT_PRIMARY);
        section.add(heading, BorderLayout.NORTH);

        String[] cols = {"Property", "City", "Agent", "Price (RWF)", "Method", "Date", "Market"};
        recentModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(recentModel);
        UITheme.styleTable(table);

        // Apply alternating row renderer to all columns
        AlternatingRowRenderer renderer = new AlternatingRowRenderer();
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
        // Status-colour the Market column (index 6)
        table.getColumnModel().getColumn(6).setCellRenderer(new StatusCellRenderer());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));
        scroll.setPreferredSize(new Dimension(0, 260));
        section.add(scroll, BorderLayout.CENTER);
        return section;
    }

    // ─────────────────────────────────────────────────────────────────────
    //  Data Loading
    // ─────────────────────────────────────────────────────────────────────

    private void loadData() {
        // Show loading state
        kpiProperties.setText("…");
        kpiAgents.setText("…");
        kpiValuations.setText("…");
        kpiAvgPrice.setText("…");
        recentModel.setRowCount(0);

        new Thread(() -> {
            List<Property> propList = propCtrl.loadAll();
            int propCount  = propList.size();
            int agentCount = CurrentSession.getInstance().isAdmin()
                ? agentCtrl.loadAll().size() : 0;
            List<Valuation> valuations = valCtrl.loadAll();
            int valCount = valuations.size();

            double avgPrice = valuations.stream()
                .filter(v -> v.getEstimatedPrice() != null)
                .mapToDouble(Valuation::getEstimatedPrice)
                .average().orElse(0);

            // Take last 10 for the table
            List<Valuation> recent = valuations.subList(
                Math.max(0, valuations.size() - 10), valuations.size());

            SwingUtilities.invokeLater(() -> {
                kpiProperties.setText(String.valueOf(propCount));
                kpiAgents.setText(CurrentSession.getInstance().isAdmin()
                    ? String.valueOf(agentCount) : "N/A");
                kpiValuations.setText(String.valueOf(valCount));
                kpiAvgPrice.setText(avgPrice > 0
                    ? String.format("%,.0f", avgPrice) : "—");

                recentModel.setRowCount(0);
                for (Valuation v : recent) {
                    recentModel.addRow(new Object[]{
                        v.getProperty() != null ? v.getProperty().getAddress() : "—",
                        v.getProperty() != null ? v.getProperty().getCity() : "—",
                        v.getAgent() != null ? v.getAgent().getFullName() : "—",
                        v.getEstimatedPrice() != null
                            ? String.format("%,.0f", v.getEstimatedPrice()) : "—",
                        v.getMethod(),
                        v.getValuationDate(),
                        v.getMarketCondition()
                    });
                }
                updateDashboardChart(propList);
            });
        }).start();
    }

    private void updateDashboardChart(List<Property> properties) {
        chartArea.removeAll();
        
        DefaultPieDataset dataset = new DefaultPieDataset();
        Map<String, Long> counts = properties.stream()
            .collect(Collectors.groupingBy(Property::getStatus, Collectors.counting()));
        
        counts.forEach(dataset::setValue);

        JFreeChart chart = ChartFactory.createPieChart(
            "Market Composition",
            dataset,
            true, true, false
        );
        
        chart.setBackgroundPaint(UITheme.BG_CARD);
        chart.setBorderVisible(false);
        
        org.jfree.chart.plot.PiePlot plot = (org.jfree.chart.plot.PiePlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setShadowPaint(null);
        plot.setLabelBackgroundPaint(new Color(255, 255, 255, 180));
        plot.setLabelOutlinePaint(null);
        plot.setLabelShadowPaint(null);
        plot.setLabelFont(UITheme.FONT_SMALL);
        
        // Custom colours for status
        plot.setSectionPaint("AVAILABLE", UITheme.STATUS_AVAILABLE);
        plot.setSectionPaint("SOLD",      UITheme.STATUS_SOLD);
        plot.setSectionPaint("RENTED",    UITheme.STATUS_RENTED);
        plot.setSectionPaint("All Status", UITheme.BORDER);
        
        // Make it a bit like a donut by adjusting the interior gap
        plot.setInteriorGap(0.08);
        
        chart.getTitle().setFont(UITheme.FONT_BOLD);
        chart.getTitle().setPaint(UITheme.TEXT_PRIMARY);
        chart.getTitle().setMargin(0, 0, 10, 0);
        
        if (chart.getLegend() != null) {
            chart.getLegend().setFrame(org.jfree.chart.block.BlockBorder.NONE);
            chart.getLegend().setItemFont(UITheme.FONT_SMALL);
            chart.getLegend().setBackgroundPaint(UITheme.BG_CARD);
        }

        ChartPanel cp = new ChartPanel(chart);
        cp.setOpaque(false);
        cp.setBackground(UITheme.BG_CARD);
        chartArea.add(cp, BorderLayout.CENTER);
        chartArea.revalidate();
        chartArea.repaint();
    }
}
