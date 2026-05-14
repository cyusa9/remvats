package rw.ac.auca.realestate.client;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

/**
 * Central design token registry.
 * All colours, fonts, and borders are defined here — never hardcoded in views.
 */
public final class UITheme {

    private UITheme() {}

    // ── Colours ───────────────────────────────────────────────────────────
    public static final Color PRIMARY        = new Color(30, 58, 138);   // #1E3A8A dark blue
    public static final Color PRIMARY_LIGHT  = new Color(59, 130, 246);  // #3B82F6 medium blue
    public static final Color PRIMARY_HOVER  = new Color(37, 99, 235);   // #2563EB
    public static final Color SUCCESS        = new Color(22, 163, 74);   // #16A34A green
    public static final Color DANGER         = new Color(220, 38, 38);   // #DC2626 red
    public static final Color WARNING        = new Color(234, 88, 12);   // #EA580C orange
    public static final Color BG_PAGE        = new Color(248, 250, 252); // #F8FAFC near-white
    public static final Color BG_CARD        = Color.WHITE;
    public static final Color BG_SIDEBAR     = new Color(15, 23, 42);    // #0F172A very dark
    public static final Color SIDEBAR_TEXT   = new Color(203, 213, 225); // #CBD5E1 light grey
    public static final Color SIDEBAR_ACTIVE = new Color(30, 58, 138);   // same as PRIMARY
    public static final Color BORDER         = new Color(226, 232, 240); // #E2E8F0
    public static final Color TEXT_PRIMARY   = new Color(15, 23, 42);    // #0F172A
    public static final Color TEXT_SECONDARY = new Color(100, 116, 139); // #64748B
    public static final Color TABLE_HEADER   = new Color(30, 58, 138);
    public static final Color TABLE_ALT_ROW  = new Color(241, 245, 249); // #F1F5F9

    // Status badge colours
    public static final Color STATUS_AVAILABLE = new Color(22, 163, 74);
    public static final Color STATUS_SOLD      = new Color(220, 38, 38);
    public static final Color STATUS_RENTED    = new Color(234, 88, 12);
    public static final Color STATUS_DELETED   = new Color(148, 163, 184);

    // ── Fonts ─────────────────────────────────────────────────────────────
    public static final Font FONT_TITLE    = new Font("Inter", Font.BOLD, 22);
    public static final Font FONT_HEADING  = new Font("Inter", Font.BOLD, 15);
    public static final Font FONT_BODY     = new Font("Inter", Font.PLAIN, 13);
    public static final Font FONT_SMALL    = new Font("Inter", Font.PLAIN, 11);
    public static final Font FONT_BOLD     = new Font("Inter", Font.BOLD, 13);
    public static final Font FONT_TABLE_H  = new Font("Inter", Font.BOLD, 12);
    public static final Font FONT_TABLE    = new Font("Inter", Font.PLAIN, 12);
    public static final Font FONT_SIDEBAR  = new Font("Inter", Font.PLAIN, 13);
    public static final Font FONT_KPI_NUM  = new Font("Inter", Font.BOLD, 28);
    public static final Font FONT_KPI_LBL  = new Font("Inter", Font.PLAIN, 12);

    // ── Borders ───────────────────────────────────────────────────────────
    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(16, 16, 16, 16)
        );
    }

    public static Border fieldBorder() {
        return BorderFactory.createLineBorder(BORDER, 1);
    }

    public static Border fieldBorderValid() {
        return BorderFactory.createLineBorder(SUCCESS, 2);
    }

    public static Border fieldBorderInvalid() {
        return BorderFactory.createLineBorder(DANGER, 2);
    }

    // ── Button factory ────────────────────────────────────────────────────

    public static JButton primaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        addHoverEffect(btn, PRIMARY, PRIMARY_HOVER);
        return btn;
    }

    public static JButton dangerButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(DANGER);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        return btn;
    }

    public static JButton secondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(241, 245, 249));
        btn.setForeground(TEXT_PRIMARY);
        btn.setFont(FONT_BODY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(true);
        btn.setBorder(BorderFactory.createLineBorder(BORDER));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton successButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(SUCCESS);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        return btn;
    }

    // ── Status badge label ────────────────────────────────────────────────

    public static JLabel statusBadge(String status) {
        JLabel lbl = new JLabel(" " + status + " ");
        lbl.setFont(FONT_SMALL);
        lbl.setForeground(Color.WHITE);
        lbl.setOpaque(true);
        lbl.setBackground(statusColor(status));
        lbl.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        return lbl;
    }

    public static Color statusColor(String status) {
        if (status == null) return STATUS_DELETED;
        return switch (status) {
            case "AVAILABLE" -> STATUS_AVAILABLE;
            case "SOLD"      -> STATUS_SOLD;
            case "RENTED"    -> STATUS_RENTED;
            default          -> STATUS_DELETED;
        };
    }

    // ── KPI card ──────────────────────────────────────────────────────────

    public static JPanel kpiCard(String label, String value, Color accent) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(20, 24, 20, 24)
        ));

        JLabel valLbl = new JLabel(value);
        valLbl.setFont(FONT_KPI_NUM);
        valLbl.setForeground(accent);
        valLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel nameLbl = new JLabel(label);
        nameLbl.setFont(FONT_KPI_LBL);
        nameLbl.setForeground(TEXT_SECONDARY);
        nameLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(valLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(nameLbl);
        return card;
    }

    // ── Table styling ─────────────────────────────────────────────────────
    public static void styleTable(JTable table) {
        table.setFont(FONT_TABLE);
        table.setRowHeight(32);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(219, 234, 254)); // blue-100
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setBackground(BG_CARD);
        table.getTableHeader().setFont(FONT_TABLE_H);
        table.getTableHeader().setBackground(TABLE_HEADER);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        table.setAutoCreateRowSorter(true);
    }

    // ── Hover effects ─────────────────────────────────────────────────────
    public static void addHoverEffect(JButton button, Color normalBg, Color hoverBg) {
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                if (button.isEnabled()) button.setBackground(hoverBg);
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(normalBg);
            }
        });
    }
}
