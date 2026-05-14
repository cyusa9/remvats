package rw.ac.auca.realestate.view;

import rw.ac.auca.realestate.client.UITheme;
import rw.ac.auca.realestate.controller.GuestController;
import rw.ac.auca.realestate.entity.MarketTrend;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Comparator;
import java.util.stream.Collectors;

public class TrendPanel extends JPanel {

    private final GuestController controller = new GuestController();

    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> cityFilter;
    private JComboBox<String> yearFilter;
    private JComboBox<String> typeFilter;
    private JLabel summaryLabel;
    private JPanel chartContainer;

    private static final String[] COLUMNS = {
        "City", "District", "Type", "Avg Price (RWF)", "Min (RWF)", "Max (RWF)", "Transactions", "Quarter", "Year"
    };

    public TrendPanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(UITheme.BG_PAGE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // NORTH: header
        add(buildHeader(), BorderLayout.NORTH);

        // CENTER: The visual area (Chart + Table)
        JPanel content = new JPanel(new BorderLayout(0, 15));
        content.setOpaque(false);

        chartContainer = new JPanel(new BorderLayout());
        chartContainer.setBackground(UITheme.BG_CARD);
        chartContainer.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        chartContainer.setPreferredSize(new Dimension(0, 240));

        content.add(chartContainer, BorderLayout.NORTH);
        content.add(buildCenterPanel(), BorderLayout.CENTER);

        add(content, BorderLayout.CENTER);
    }

    // ─────────────────────────────────────────────────────────────────────

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JLabel title = new JLabel("Market Trends");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);

        JLabel sub = new JLabel("Rwanda real estate price trends by city, type and quarter");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(UITheme.TEXT_SECONDARY);

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        left.add(title);
        left.add(Box.createVerticalStrut(3));
        left.add(sub);
        header.add(left, BorderLayout.WEST);

        JButton refreshBtn = UITheme.secondaryButton("↻  Refresh");
        refreshBtn.addActionListener(e -> refresh());
        header.add(refreshBtn, BorderLayout.EAST);
        return header;
    }

    private JPanel buildCenterPanel() {
        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);

        // ── Filter bar ────────────────────────────────────────────────────
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        bar.setBackground(UITheme.BG_CARD);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1),
            BorderFactory.createEmptyBorder(0, 12, 0, 12)
        ));

        cityFilter = new JComboBox<>(new String[]{"All Cities","Kigali","Musanze","Huye","Rubavu","Rusizi","Nyagatare"});
        yearFilter = new JComboBox<>(new String[]{"All Years","2024","2025","2026"});
        typeFilter = new JComboBox<>(new String[]{"All Types","APARTMENT","HOUSE","COMMERCIAL","PLOT"});

        for (JComboBox<?> cb : new JComboBox[]{cityFilter, yearFilter, typeFilter}) cb.setFont(UITheme.FONT_BODY);

        JButton applyBtn = UITheme.primaryButton("Apply Filter");
        JButton clearBtn = UITheme.secondaryButton("Clear");
        applyBtn.addActionListener(e -> refresh());
        clearBtn.addActionListener(e -> {
            cityFilter.setSelectedIndex(0);
            yearFilter.setSelectedIndex(0);
            typeFilter.setSelectedIndex(0);
            refresh();
        });

        bar.add(new JLabel("City:")); bar.add(cityFilter);
        bar.add(new JLabel("Year:")); bar.add(yearFilter);
        bar.add(new JLabel("Type:")); bar.add(typeFilter);
        bar.add(applyBtn); bar.add(clearBtn);
        center.add(bar, BorderLayout.NORTH);

        // ── Table — takes all remaining space ─────────────────────────────
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);

        AlternatingRowRenderer def = new AlternatingRowRenderer();
        for (int i = 0; i < COLUMNS.length; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(def);
        }
        // Right-align numeric columns
        javax.swing.table.DefaultTableCellRenderer rightAlign = new AlternatingRowRenderer();
        rightAlign.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int col : new int[]{3, 4, 5, 6}) {
            table.getColumnModel().getColumn(col).setCellRenderer(rightAlign);
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));
        center.add(scroll, BorderLayout.CENTER);   // ← CENTER fills all space

        // ── Summary bar ───────────────────────────────────────────────────
        JPanel summaryBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        summaryBar.setBackground(new Color(241, 245, 249));
        summaryBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));
        summaryLabel = new JLabel("  Loading market data…");
        summaryLabel.setFont(UITheme.FONT_SMALL);
        summaryLabel.setForeground(UITheme.TEXT_SECONDARY);
        summaryBar.add(summaryLabel);
        center.add(summaryBar, BorderLayout.SOUTH);

        // Load data now that components exist
        refresh();
        return center;
    }

    // ─────────────────────────────────────────────────────────────────────

    public void refresh() {
        if (tableModel == null || summaryLabel == null) return;

        tableModel.setRowCount(0);
        summaryLabel.setText("  Loading…");
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        String sc = (String) cityFilter.getSelectedItem();
        String sy = (String) yearFilter.getSelectedItem();
        String st = (String) typeFilter.getSelectedItem();

        new Thread(() -> {
            List<MarketTrend> trends;
            if (!"All Cities".equals(sc) && !"All Years".equals(sy)) {
                try { trends = controller.loadTrendsByCityAndYear(sc, Integer.parseInt(sy)); }
                catch (NumberFormatException e) { trends = controller.loadAllTrends(); }
            } else if (!"All Types".equals(st)) {
                trends = controller.loadTrendsByPropertyType(st);
            } else {
                trends = controller.loadAllTrends();
            }

            List<MarketTrend> filtered = trends.stream()
                .filter(t -> "All Cities".equals(sc) || sc.equals(t.getCity()))
                .filter(t -> "All Years".equals(sy) || sy.equals(String.valueOf(t.getYear())))
                .filter(t -> "All Types".equals(st) || st.equals(t.getPropertyType()))
                .collect(Collectors.toList());

            double avgOfAvgs = filtered.stream()
                .filter(t -> t.getAvgPrice() != null)
                .mapToDouble(MarketTrend::getAvgPrice).average().orElse(0);
            int totalTx = filtered.stream()
                .filter(t -> t.getTransactionCount() != null)
                .mapToInt(MarketTrend::getTransactionCount).sum();

            SwingUtilities.invokeLater(() -> {
                setCursor(Cursor.getDefaultCursor());
                tableModel.setRowCount(0);
                if (filtered.isEmpty()) {
                    summaryLabel.setText("  No trend data found for the selected filters.");
                } else {
                    for (MarketTrend t : filtered) {
                        tableModel.addRow(new Object[]{
                            t.getCity(),
                            t.getDistrict() != null ? t.getDistrict() : "—",
                            t.getPropertyType(),
                            t.getAvgPrice() != null ? String.format("%,.0f", t.getAvgPrice()) : "—",
                            t.getMinPrice() != null ? String.format("%,.0f", t.getMinPrice()) : "—",
                            t.getMaxPrice() != null ? String.format("%,.0f", t.getMaxPrice()) : "—",
                            t.getTransactionCount() != null ? t.getTransactionCount() : "—",
                            "Q" + t.getQuarter(),
                            t.getYear()
                        });
                    }
                    summaryLabel.setText(String.format(
                        "  %d records  ·  Avg price: RWF %,.0f  ·  Total transactions: %d",
                        filtered.size(), avgOfAvgs, totalTx));
                }
                updateChart(filtered);
            });
        }).start();
    }

    private void updateChart(List<MarketTrend> trends) {
        chartContainer.removeAll();

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        // Group by City/Year or Quarter
        List<MarketTrend> sorted = trends.stream()
            .sorted(Comparator.comparing(MarketTrend::getYear).thenComparing(MarketTrend::getQuarter))
            .limit(12) // Show last 12 data points to keep it clean
            .collect(Collectors.toList());

        for (MarketTrend t : sorted) {
            String label = "Q" + t.getQuarter() + " " + t.getYear();
            dataset.addValue(t.getAvgPrice() != null ? t.getAvgPrice() : 0, "Avg Price", label);
        }

        JFreeChart lineChart = ChartFactory.createLineChart(
            null, // Title handled by header
            "Time Period",
            "Price (RWF)",
            dataset,
            PlotOrientation.VERTICAL,
            false, true, false
        );

        // Customise chart look to match UITheme
        lineChart.setBackgroundPaint(UITheme.BG_CARD);
        lineChart.getCategoryPlot().setBackgroundPaint(Color.WHITE);
        lineChart.getCategoryPlot().setRangeGridlinePaint(UITheme.BORDER);
        lineChart.getCategoryPlot().getRenderer().setSeriesPaint(0, UITheme.PRIMARY);

        ChartPanel cp = new ChartPanel(lineChart);
        cp.setOpaque(false);
        cp.setBackground(UITheme.BG_CARD);
        chartContainer.add(cp, BorderLayout.CENTER);
        chartContainer.revalidate();
        chartContainer.repaint();
    }
}
