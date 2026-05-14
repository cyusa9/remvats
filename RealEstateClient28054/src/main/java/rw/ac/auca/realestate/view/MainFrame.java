package rw.ac.auca.realestate.view;

import rw.ac.auca.realestate.client.CurrentSession;
import rw.ac.auca.realestate.client.UITheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Main application shell — dark sidebar + CardLayout content area.
 * Navigation is role-based: ADMIN sees all panels, AGENT sees a subset.
 */
public class MainFrame extends JFrame {

    private final String username;
    private final String role;

    private JPanel contentArea;
    private CardLayout cardLayout;
    private JButton activeNavBtn;
    private java.util.Map<String, JPanel> panels = new java.util.HashMap<>();

    // Panel name constants
    public static final String DASHBOARD  = "Dashboard";
    public static final String PROPERTIES = "Properties";
    public static final String VALUATIONS = "Valuations";
    public static final String AGENTS     = "Agents";
    public static final String TRENDS     = "Trends";
    public static final String USERS      = "Users";

    public MainFrame(String username, String role) {
        this.username = username;
        this.role     = role;
        setTitle("REMVATS — Rwanda Realty Hub  |  " + username + "  [" + role + "]");
        setSize(1380, 820);
        setMinimumSize(new Dimension(1100, 700));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        buildUI();
        showPanel(DASHBOARD);
    }

    // ─────────────────────────────────────────────────────────────────────
    //  UI Construction
    // ─────────────────────────────────────────────────────────────────────

    private void buildUI() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BG_PAGE);

        add(buildTopBar(),  BorderLayout.NORTH);
        add(buildSidebar(), BorderLayout.WEST);
        add(buildContent(), BorderLayout.CENTER);
    }

    // ── Top bar ───────────────────────────────────────────────────────────

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.PRIMARY);
        bar.setPreferredSize(new Dimension(0, 48));
        bar.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

        JLabel appName = new JLabel("Rwanda Realty Hub — REMVATS");
        appName.setFont(UITheme.FONT_HEADING);
        appName.setForeground(Color.WHITE);
        bar.add(appName, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8));
        right.setOpaque(false);

        JLabel userLbl = new JLabel("👤  " + username + "  ·  " + role);
        userLbl.setFont(UITheme.FONT_SMALL);
        userLbl.setForeground(new Color(186, 230, 253));
        right.add(userLbl);

        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ── Sidebar ───────────────────────────────────────────────────────────

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UITheme.BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(16, 0, 16, 0));

        // Brand area
        JLabel brand = new JLabel("  RRH");
        brand.setFont(new Font("Inter", Font.BOLD, 18));
        brand.setForeground(Color.WHITE);
        brand.setBorder(BorderFactory.createEmptyBorder(8, 20, 20, 20));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(brand);

        // Separator
        sidebar.add(sidebarSeparator());

        // Navigation items — role-based
        sidebar.add(navItem("⊞", DASHBOARD,  DASHBOARD));
        sidebar.add(navItem("🏠", "Properties", PROPERTIES));
        sidebar.add(navItem("📋", "Valuations", VALUATIONS));

        if ("ADMIN".equals(role)) {
            sidebar.add(navItem("👥", "Agents", AGENTS));
        }

        sidebar.add(navItem("📈", "Trends", TRENDS));

        if ("ADMIN".equals(role)) {
            sidebar.add(navItem("🔑", "Users", USERS));
        }

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(sidebarSeparator());

        // Logout
        JButton logoutBtn = buildNavButton("⏻", "Logout");
        logoutBtn.setForeground(new Color(252, 165, 165)); // red-300
        logoutBtn.addActionListener(e -> {
            CurrentSession.getInstance().logout();
            this.dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        });
        sidebar.add(logoutBtn);

        return sidebar;
    }

    private JPanel sidebarSeparator() {
        JPanel sep = new JPanel();
        sep.setBackground(new Color(30, 41, 59));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
        return sep;
    }

    private JButton navItem(String icon, String label, String panelName) {
        JButton btn = buildNavButton(icon, label);
        btn.addActionListener(e -> {
            if (canSwitchPanel()) {
                setActiveNav(btn);
                showPanel(panelName);
            }
        });
        return btn;
    }

    private boolean canSwitchPanel() {
        Component current = null;
        for (Component c : contentArea.getComponents()) {
            if (c.isVisible()) { current = c; break; }
        }
        
        if (current instanceof DirtyCheckable) {
            if (((DirtyCheckable) current).isDirty()) {
                int c = JOptionPane.showConfirmDialog(this,
                    "You have unsaved changes. Discard them?", "Confirm Navigation",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                return c == JOptionPane.YES_OPTION;
            }
        }
        return true;
    }

    private JButton buildNavButton(String icon, String label) {
        JButton btn = new JButton(icon + "  " + label) {
            @Override protected void paintComponent(Graphics g) {
                if (getBackground() != UITheme.BG_SIDEBAR) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(getBackground());
                    g2.fillRoundRect(8, 2, getWidth() - 16, getHeight() - 4, 8, 8);
                    g2.dispose();
                }
                super.paintComponent(g);
            }
        };
        btn.setFont(UITheme.FONT_SIDEBAR);
        btn.setForeground(UITheme.SIDEBAR_TEXT);
        btn.setBackground(UITheme.BG_SIDEBAR);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Hover effect
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                if (btn != activeNavBtn) btn.setBackground(new Color(30, 41, 59));
            }
            @Override public void mouseExited(MouseEvent e) {
                if (btn != activeNavBtn) btn.setBackground(UITheme.BG_SIDEBAR);
            }
        });
        return btn;
    }

    private void setActiveNav(JButton btn) {
        if (activeNavBtn != null) {
            activeNavBtn.setBackground(UITheme.BG_SIDEBAR);
            activeNavBtn.setForeground(UITheme.SIDEBAR_TEXT);
        }
        activeNavBtn = btn;
        btn.setBackground(UITheme.SIDEBAR_ACTIVE);
        btn.setForeground(Color.WHITE);
    }

    // ── Content area ──────────────────────────────────────────────────────

    private JPanel buildContent() {
        cardLayout = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(UITheme.BG_PAGE);

        addPanel(new DashboardPanel(), DASHBOARD);
        addPanel(new PropertyPanel(),  PROPERTIES);
        addPanel(new ValuationPanel(), VALUATIONS);
        addPanel(new TrendPanel(),     TRENDS);

        if ("ADMIN".equals(role)) {
            addPanel(new AgentPanel(), AGENTS);
            addPanel(new UserPanel(),  USERS);
        }

        return contentArea;
    }

    private void addPanel(JPanel panel, String name) {
        panels.put(name, panel);
        contentArea.add(panel, name);
    }
    
    public JPanel getPanel(String name) {
        return panels.get(name);
    }

    // ─────────────────────────────────────────────────────────────────────

    public void showPanel(String panelName) {
        cardLayout.show(contentArea, panelName);
    }

    /** Interface for panels that support unsaved changes check */
    public interface DirtyCheckable {
        boolean isDirty();
    }
}
