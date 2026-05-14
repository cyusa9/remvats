package rw.ac.auca.realestate.view;

import rw.ac.auca.realestate.client.UITheme;
import rw.ac.auca.realestate.controller.GuestController;
import rw.ac.auca.realestate.entity.MarketTrend;
import rw.ac.auca.realestate.entity.Property;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class GuestFrame extends JFrame {

    private final GuestController controller = new GuestController();

    // Property tab
    private JPanel propertyGrid;
    private JScrollPane propertyScroll;
    private JTextField searchField;
    private JComboBox<String> typeFilter;
    private JComboBox<String> cityFilter;
    private JComboBox<String> statusFilter;
    private JLabel resultCount;
    private List<Property> currentProperties = new ArrayList<>();

    // Trends tab
    private JTable trendsTable;
    private DefaultTableModel trendsModel;
    private JComboBox<String> trendCityFilter;
    private JComboBox<String> trendYearFilter;
    private JLabel trendSummary;
    private JPanel trendChartArea;

    private static final String[] TREND_COLS = {
        "City", "Type", "Avg Price (RWF)", "Min", "Max", "Transactions", "Q", "Year"
    };

    // Card dimensions
    private static final int CARD_W   = 260;
    private static final int CARD_H   = 300;
    private static final int CARD_GAP = 16;

    public GuestFrame() {
        setTitle("REMVATS — Rwanda Real Estate Market");
        setSize(1280, 820);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        buildUI();
        loadProperties(null, null, "AVAILABLE", "");
    }

    // ─────────────────────────────────────────────────────────────────────
    //  Shell
    // ─────────────────────────────────────────────────────────────────────

    private void buildUI() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BG_PAGE);
        add(buildTopBar(),  BorderLayout.NORTH);
        add(buildTabs(),    BorderLayout.CENTER);
        add(buildFooter(),  BorderLayout.SOUTH);
    }

    // ── Top bar ───────────────────────────────────────────────────────────

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.PRIMARY);
        bar.setPreferredSize(new Dimension(0, 64));
        bar.setBorder(BorderFactory.createEmptyBorder(0, 28, 0, 28));

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 14));
        brand.setOpaque(false);
        JLabel logo = new JLabel("🏘");
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
        JLabel name = new JLabel("  Rwanda Realty Hub");
        name.setFont(new Font("Inter", Font.BOLD, 20));
        name.setForeground(Color.WHITE);
        JLabel tagline = new JLabel("  — Real Estate Valuation & Trends");
        tagline.setFont(UITheme.FONT_SMALL);
        tagline.setForeground(new Color(147, 197, 253));
        brand.add(logo); brand.add(name); brand.add(tagline);
        bar.add(brand, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 16));
        right.setOpaque(false);
        JLabel guestLbl = new JLabel("👁  Browsing as Guest");
        guestLbl.setFont(UITheme.FONT_SMALL);
        guestLbl.setForeground(new Color(147, 197, 253));

        JButton loginBtn = UITheme.primaryButton("🔐  Login to System");
        loginBtn.setBackground(Color.WHITE);
        loginBtn.setForeground(UITheme.PRIMARY);
        loginBtn.setFont(UITheme.FONT_BOLD);
        loginBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.WHITE, 2),
            BorderFactory.createEmptyBorder(7, 20, 7, 20)
        ));
        loginBtn.addActionListener(e -> openLogin());
        right.add(guestLbl);
        right.add(loginBtn);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ── Tabs ──────────────────────────────────────────────────────────────

    private JTabbedPane buildTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_BOLD);
        tabs.setBackground(UITheme.BG_PAGE);
        tabs.addTab("🏠  Browse Properties", buildPropertiesTab());
        tabs.addTab("📈  Market Trends",     buildTrendsTab());
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedIndex() == 1 && trendsModel.getRowCount() == 0) {
                loadTrends();
            }
        });
        return tabs;
    }

    // ── Properties tab ────────────────────────────────────────────────────

    private JPanel buildPropertiesTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setBackground(UITheme.BG_PAGE);

        // Filter bar
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filterBar.setBackground(UITheme.BG_CARD);
        filterBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER),
            BorderFactory.createEmptyBorder(0, 16, 0, 16)
        ));

        searchField = new JTextField(18);
        searchField.setFont(UITheme.FONT_BODY);
        searchField.putClientProperty("JTextField.placeholderText", "Search city or address…");
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { doSearch(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { doSearch(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { doSearch(); }
        });

        cityFilter   = new JComboBox<>(new String[]{"All Cities","Kigali","Musanze","Huye","Rubavu","Rusizi","Nyagatare"});
        typeFilter   = new JComboBox<>(new String[]{"All Types","APARTMENT","HOUSE","COMMERCIAL","PLOT"});
        statusFilter = new JComboBox<>(new String[]{"AVAILABLE","RENTED","SOLD","All Status"});
        for (JComboBox<?> cb : new JComboBox[]{cityFilter, typeFilter, statusFilter}) {
            cb.setFont(UITheme.FONT_BODY);
            cb.addActionListener(e -> doSearch());
        }

        JButton searchBtn = UITheme.primaryButton("🔍  Search");
        JButton clearBtn  = UITheme.secondaryButton("🏠  Home / Show All");
        searchBtn.addActionListener(e -> doSearch());
        clearBtn.addActionListener(e -> {
            // Reset all filters to neutral state
            searchField.setText("");
            cityFilter.setSelectedIndex(0);
            typeFilter.setSelectedIndex(0);
            statusFilter.setSelectedIndex(3); // "All Status"
            loadProperties(null, null, null, "");
        });

        resultCount = new JLabel("Loading…");
        resultCount.setFont(UITheme.FONT_SMALL);
        resultCount.setForeground(UITheme.TEXT_SECONDARY);

        filterBar.add(new JLabel("Search:")); filterBar.add(searchField);
        filterBar.add(new JLabel("City:"));   filterBar.add(cityFilter);
        filterBar.add(new JLabel("Type:"));   filterBar.add(typeFilter);
        filterBar.add(new JLabel("Status:")); filterBar.add(statusFilter);
        filterBar.add(searchBtn); filterBar.add(clearBtn);
        filterBar.add(Box.createHorizontalStrut(20));
        filterBar.add(resultCount);
        panel.add(filterBar, BorderLayout.NORTH);

        // ── Card grid — uses a panel that reflows on resize ───────────────
        // propertyGrid uses null layout; we reflow manually on resize
        propertyGrid = new JPanel(null);
        propertyGrid.setBackground(UITheme.BG_PAGE);

        // Wrap in a panel that tracks width changes and reflows cards
        JPanel gridWrapper = new JPanel(new BorderLayout()) {
            @Override public Dimension getPreferredSize() {
                return new Dimension(0, computeGridHeight(getWidth()));
            }
        };
        gridWrapper.setBackground(UITheme.BG_PAGE);
        gridWrapper.add(propertyGrid, BorderLayout.CENTER);

        propertyScroll = new JScrollPane(gridWrapper);
        propertyScroll.setBorder(null);
        propertyScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        propertyScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        propertyScroll.getVerticalScrollBar().setUnitIncrement(20);
        propertyScroll.setBackground(UITheme.BG_PAGE);
        propertyScroll.getViewport().setBackground(UITheme.BG_PAGE);

        // Reflow cards whenever the scroll pane is resized
        propertyScroll.addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) {
                reflowCards();
            }
        });

        panel.add(propertyScroll, BorderLayout.CENTER);
        return panel;
    }

    // ── Trends tab ────────────────────────────────────────────────────────

    private JPanel buildTrendsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setBackground(UITheme.BG_PAGE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        JLabel title = new JLabel("Market Trends");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);
        JLabel sub = new JLabel("Rwanda real estate price trends by city, type and quarter");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(UITheme.TEXT_SECONDARY);
        JPanel hl = new JPanel(); hl.setLayout(new BoxLayout(hl, BoxLayout.Y_AXIS)); hl.setOpaque(false);
        hl.add(title); hl.add(Box.createVerticalStrut(3)); hl.add(sub);
        header.add(hl, BorderLayout.WEST);
        JButton refreshBtn = UITheme.secondaryButton("↻  Refresh");
        refreshBtn.addActionListener(e -> loadTrends());
        header.add(refreshBtn, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);

        // Center: filter + table + summary
        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        filterBar.setBackground(UITheme.BG_CARD);
        filterBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1),
            BorderFactory.createEmptyBorder(0, 12, 0, 12)
        ));
        trendCityFilter = new JComboBox<>(new String[]{"All Cities","Kigali","Musanze","Huye","Rubavu","Rusizi","Nyagatare"});
        trendYearFilter = new JComboBox<>(new String[]{"All Years","2023","2024","2025"});
        trendCityFilter.setFont(UITheme.FONT_BODY);
        trendYearFilter.setFont(UITheme.FONT_BODY);
        JButton applyBtn = UITheme.primaryButton("Apply");
        JButton clearBtn2 = UITheme.secondaryButton("Clear");
        applyBtn.addActionListener(e -> loadTrends());
        clearBtn2.addActionListener(e -> { trendCityFilter.setSelectedIndex(0); trendYearFilter.setSelectedIndex(0); loadTrends(); });
        filterBar.add(new JLabel("City:")); filterBar.add(trendCityFilter);
        filterBar.add(new JLabel("Year:")); filterBar.add(trendYearFilter);
        filterBar.add(applyBtn); filterBar.add(clearBtn2);
        center.add(filterBar, BorderLayout.NORTH);

        trendsModel = new DefaultTableModel(TREND_COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        trendsTable = new JTable(trendsModel);
        UITheme.styleTable(trendsTable);
        AlternatingRowRenderer def = new AlternatingRowRenderer();
        for (int i = 0; i < TREND_COLS.length; i++) trendsTable.getColumnModel().getColumn(i).setCellRenderer(def);

        JScrollPane scroll = new JScrollPane(trendsTable);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        center.add(scroll, BorderLayout.CENTER);

        trendSummary = new JLabel("  Select filters and click Apply.");
        trendSummary.setFont(UITheme.FONT_SMALL);
        trendSummary.setForeground(UITheme.TEXT_SECONDARY);
        JPanel summaryBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        summaryBar.setBackground(new Color(241, 245, 249));
        summaryBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));
        summaryBar.add(trendSummary);
        center.add(summaryBar, BorderLayout.SOUTH);
 
        // Right: Chart
        trendChartArea = new JPanel(new BorderLayout());
        trendChartArea.setBackground(UITheme.BG_CARD);
        trendChartArea.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        trendChartArea.setPreferredSize(new Dimension(500, 0));
        
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, center, trendChartArea);
        split.setResizeWeight(0.6);
        split.setDividerSize(4);
        split.setBorder(null);
        panel.add(split, BorderLayout.CENTER);

        loadTrends();
        return panel;
    }

    // ── Footer ────────────────────────────────────────────────────────────

    private JPanel buildFooter() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bar.setBackground(UITheme.BG_SIDEBAR);
        bar.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
        JLabel lbl = new JLabel("Rwanda Realty Hub  ·  REMVATS  ·  Real Estate Valuation & Trends  ·  Kigali, Rwanda");
        lbl.setFont(UITheme.FONT_SMALL);
        lbl.setForeground(new Color(100, 116, 139));
        bar.add(lbl);
        return bar;
    }

    // ─────────────────────────────────────────────────────────────────────
    //  Card Grid Layout (vertical-only scroll, no horizontal overflow)
    // ─────────────────────────────────────────────────────────────────────

    /** Compute how many columns fit in the available width. */
    private int columnsFor(int availableWidth) {
        int cols = (availableWidth - CARD_GAP) / (CARD_W + CARD_GAP);
        return Math.max(1, cols);
    }

    /** Compute total grid height for the given width. */
    private int computeGridHeight(int availableWidth) {
        if (currentProperties.isEmpty()) return 120;
        int cols = columnsFor(availableWidth);
        int rows = (int) Math.ceil((double) currentProperties.size() / cols);
        return CARD_GAP + rows * (CARD_H + CARD_GAP) + CARD_GAP;
    }

    /** Place all cards at absolute positions based on current width. */
    private void reflowCards() {
        if (propertyGrid == null) return;
        int available = propertyScroll.getViewport().getWidth();
        if (available <= 0) available = propertyScroll.getWidth() - 20;
        if (available <= 0) return;

        int cols = columnsFor(available);
        // Centre the grid horizontally
        int totalGridW = cols * CARD_W + (cols + 1) * CARD_GAP;
        int offsetX = Math.max(CARD_GAP, (available - totalGridW) / 2);

        Component[] cards = propertyGrid.getComponents();
        for (int i = 0; i < cards.length; i++) {
            int col = i % cols;
            int row = i / cols;
            int x = offsetX + col * (CARD_W + CARD_GAP);
            int y = CARD_GAP + row * (CARD_H + CARD_GAP);
            cards[i].setBounds(x, y, CARD_W, CARD_H);
        }

        int totalH = computeGridHeight(available);
        propertyGrid.setPreferredSize(new Dimension(available, totalH));
        propertyGrid.revalidate();
        propertyGrid.repaint();
        // Tell the scroll pane wrapper to recalculate
        propertyScroll.getViewport().getView().revalidate();
    }

    // ─────────────────────────────────────────────────────────────────────
    //  Data Loading
    // ─────────────────────────────────────────────────────────────────────

    private void doSearch() {
        String keyword = searchField.getText().trim().toLowerCase();
        String type    = "All Types".equals(typeFilter.getSelectedItem()) ? null : (String) typeFilter.getSelectedItem();
        String city    = "All Cities".equals(cityFilter.getSelectedItem()) ? null : (String) cityFilter.getSelectedItem();
        // "All Status" = no filter; anything else = filter by that status
        String statusSel = (String) statusFilter.getSelectedItem();
        String status  = "All Status".equals(statusSel) ? null : statusSel;
        String effectiveCity = (city != null) ? city : (keyword.isEmpty() ? null : keyword);
        loadProperties(effectiveCity, type, status, keyword);
    }

    private void loadProperties(String city, String type, String status, String keyword) {
        propertyGrid.removeAll();
        currentProperties.clear();
        resultCount.setText("Loading…");
        propertyGrid.revalidate();
        propertyGrid.repaint();

        new Thread(() -> {
            List<Property> list = controller.loadProperties(city, type, status);

            // Client-side keyword filter on address/district
            final String kw = keyword.toLowerCase().trim();
            if (!kw.isEmpty() && city == null) {
                list = list.stream()
                    .filter(p -> p.getAddress().toLowerCase().contains(kw)
                              || p.getCity().toLowerCase().contains(kw)
                              || (p.getDistrict() != null && p.getDistrict().toLowerCase().contains(kw)))
                    .collect(Collectors.toList());
            }

            final List<Property> finalList = list;
            SwingUtilities.invokeLater(() -> {
                currentProperties = new ArrayList<>(finalList);
                propertyGrid.removeAll();

                if (finalList.isEmpty()) {
                    JLabel empty = new JLabel("No properties found matching your search.");
                    empty.setFont(UITheme.FONT_BODY);
                    empty.setForeground(UITheme.TEXT_SECONDARY);
                    empty.setBounds(40, 40, 500, 40);
                    propertyGrid.add(empty);
                } else {
                    for (Property p : finalList) {
                        propertyGrid.add(buildPropertyCard(p));
                    }
                }

                resultCount.setText(finalList.size() + " propert" + (finalList.size() == 1 ? "y" : "ies") + " found");
                // Trigger reflow after a short delay to let the viewport settle
                SwingUtilities.invokeLater(this::reflowCards);
            });
        }).start();
    }

    private void loadTrends() {
        if (trendsModel == null) return;
        trendsModel.setRowCount(0);
        trendSummary.setText("  Loading…");
        new Thread(() -> {
            List<MarketTrend> trends = controller.loadAllTrends();
            String sc = (String) trendCityFilter.getSelectedItem();
            String sy = (String) trendYearFilter.getSelectedItem();
            List<MarketTrend> filtered = trends.stream()
                .filter(t -> "All Cities".equals(sc) || sc.equals(t.getCity()))
                .filter(t -> "All Years".equals(sy) || sy.equals(String.valueOf(t.getYear())))
                .collect(Collectors.toList());

            double avg = filtered.stream().filter(t -> t.getAvgPrice() != null)
                .mapToDouble(MarketTrend::getAvgPrice).average().orElse(0);
            int tx = filtered.stream().filter(t -> t.getTransactionCount() != null)
                .mapToInt(MarketTrend::getTransactionCount).sum();

            SwingUtilities.invokeLater(() -> {
                trendsModel.setRowCount(0);
                if (filtered.isEmpty()) {
                    trendSummary.setText("  No data for selected filters.");
                } else {
                    for (MarketTrend t : filtered) {
                        trendsModel.addRow(new Object[]{
                            t.getCity(), t.getPropertyType(),
                            t.getAvgPrice() != null ? String.format("%,.0f", t.getAvgPrice()) : "—",
                            t.getMinPrice() != null ? String.format("%,.0f", t.getMinPrice()) : "—",
                            t.getMaxPrice() != null ? String.format("%,.0f", t.getMaxPrice()) : "—",
                            t.getTransactionCount() != null ? t.getTransactionCount() : "—",
                            "Q" + t.getQuarter(), t.getYear()
                        });
                    }
                    trendSummary.setText(String.format(
                        "  %d records  ·  Avg price: RWF %,.0f  ·  Total transactions: %d",
                        filtered.size(), avg, tx));
                }
                updateTrendChart(filtered);
            });
        }).start();
    }

    private void updateTrendChart(List<MarketTrend> trends) {
        trendChartArea.removeAll();
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        List<MarketTrend> sorted = trends.stream()
            .sorted(Comparator.comparing(MarketTrend::getYear).thenComparing(MarketTrend::getQuarter))
            .limit(10)
            .collect(Collectors.toList());

        for (MarketTrend t : sorted) {
            dataset.addValue(t.getAvgPrice() != null ? t.getAvgPrice() : 0, "Price", "Q" + t.getQuarter() + " " + t.getYear());
        }

        JFreeChart chart = ChartFactory.createLineChart(
            "Price Progression", "Quarter", "RWF", dataset,
            PlotOrientation.VERTICAL, false, true, false
        );

        chart.setBackgroundPaint(UITheme.BG_CARD);
        chart.getCategoryPlot().setBackgroundPaint(Color.WHITE);
        chart.getCategoryPlot().setRangeGridlinePaint(UITheme.BORDER);
        chart.getCategoryPlot().getRenderer().setSeriesPaint(0, UITheme.PRIMARY);

        ChartPanel cp = new ChartPanel(chart);
        cp.setOpaque(false);
        trendChartArea.add(cp, BorderLayout.CENTER);
        trendChartArea.revalidate();
        trendChartArea.repaint();
    }

    // ─────────────────────────────────────────────────────────────────────
    //  Property Card
    // ─────────────────────────────────────────────────────────────────────

    private JPanel buildPropertyCard(Property p) {
        JPanel card = new JPanel(new BorderLayout(0, 0));
        card.setBackground(UITheme.BG_CARD);
        card.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));

        // Image
        JLabel imgLabel = new JLabel();
        imgLabel.setPreferredSize(new Dimension(CARD_W, 160));
        imgLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imgLabel.setVerticalAlignment(SwingConstants.CENTER);
        imgLabel.setOpaque(true);
        imgLabel.setBackground(typeColor(p.getPropertyType()));

        if (p.getImagePath() != null) {
            new Thread(() -> {
                try {
                    File f = new File(p.getImagePath());
                    if (f.exists()) {
                        BufferedImage img = ImageIO.read(f);
                        Image scaled = img.getScaledInstance(CARD_W, 160, Image.SCALE_SMOOTH);
                        SwingUtilities.invokeLater(() -> { imgLabel.setIcon(new ImageIcon(scaled)); imgLabel.setText(""); });
                    } else setPlaceholder(imgLabel, p.getPropertyType());
                } catch (Exception e) { setPlaceholder(imgLabel, p.getPropertyType()); }
            }).start();
        } else setPlaceholder(imgLabel, p.getPropertyType());

        card.add(imgLabel, BorderLayout.NORTH);

        // Info
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBackground(UITheme.BG_CARD);
        info.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JPanel badges = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        badges.setOpaque(false);
        JLabel statusBadge = new JLabel(" " + p.getStatus() + " ");
        statusBadge.setFont(UITheme.FONT_SMALL);
        statusBadge.setForeground(Color.WHITE);
        statusBadge.setOpaque(true);
        statusBadge.setBackground(UITheme.statusColor(p.getStatus()));
        statusBadge.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        JLabel typeLbl = new JLabel(p.getPropertyType());
        typeLbl.setFont(UITheme.FONT_SMALL);
        typeLbl.setForeground(UITheme.TEXT_SECONDARY);
        badges.add(statusBadge); badges.add(typeLbl);
        badges.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel addrLbl = new JLabel(truncate(p.getAddress(), 30));
        addrLbl.setFont(UITheme.FONT_BOLD);
        addrLbl.setForeground(UITheme.PRIMARY);
        addrLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel cityLbl = new JLabel(p.getCity() + (p.getDistrict() != null ? " · " + p.getDistrict() : ""));
        cityLbl.setFont(UITheme.FONT_SMALL);
        cityLbl.setForeground(UITheme.TEXT_SECONDARY);
        cityLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        String det = p.getAreaM2() + " m²";
        if (p.getBedrooms() != null) det += "  ·  " + p.getBedrooms() + " bed";
        if (p.getBathrooms() != null) det += "  ·  " + p.getBathrooms() + " bath";
        JLabel detLbl = new JLabel(det);
        detLbl.setFont(UITheme.FONT_SMALL);
        detLbl.setForeground(UITheme.TEXT_SECONDARY);
        detLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        info.add(badges);
        info.add(Box.createVerticalStrut(5));
        info.add(addrLbl);
        info.add(Box.createVerticalStrut(2));
        info.add(cityLbl);
        info.add(Box.createVerticalStrut(5));
        info.add(detLbl);
        card.add(info, BorderLayout.CENTER);

        // Hover
        card.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                card.setBorder(BorderFactory.createLineBorder(UITheme.PRIMARY, 2));
            }
            @Override public void mouseExited(MouseEvent e) {
                card.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));
            }
        });
        return card;
    }

    // ─────────────────────────────────────────────────────────────────────
    //  Helpers
    // ─────────────────────────────────────────────────────────────────────

    private void setPlaceholder(JLabel lbl, String type) {
        SwingUtilities.invokeLater(() -> {
            lbl.setIcon(null);
            lbl.setText(type);
            lbl.setFont(UITheme.FONT_BOLD);
            lbl.setForeground(new Color(255, 255, 255, 160));
            lbl.setBackground(typeColor(type));
        });
    }

    private Color typeColor(String type) {
        if (type == null) return UITheme.PRIMARY;
        return switch (type) {
            case "HOUSE"      -> UITheme.PRIMARY_LIGHT;
            case "COMMERCIAL" -> UITheme.TEXT_SECONDARY;
            case "PLOT"       -> new Color(100, 140, 80);
            default           -> UITheme.PRIMARY;
        };
    }

    private String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max - 1) + "…" : s;
    }

    private void openLogin() {
        this.setVisible(false);
        SwingUtilities.invokeLater(() -> new LoginFrame(this).setVisible(true));
    }
}
