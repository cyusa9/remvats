package rw.ac.auca.realestate.view;

import rw.ac.auca.realestate.client.Toast;
import rw.ac.auca.realestate.client.UITheme;
import rw.ac.auca.realestate.controller.ValuationController;
import rw.ac.auca.realestate.entity.Property;
import rw.ac.auca.realestate.entity.Valuation;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ValuationPanel extends JPanel {

    private final ValuationController controller = new ValuationController();

    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel countLabel;

    private static final String[] COLUMNS = {
        "ID", "Property Address", "City", "Agent", "Price (RWF)", "Method", "Date", "Market"
    };

    public ValuationPanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(UITheme.BG_PAGE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        buildHeader();
        buildTable();
        refresh();
    }

    private void buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JLabel title = new JLabel("Valuations");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);

        countLabel = new JLabel("Loading…");
        countLabel.setFont(UITheme.FONT_SMALL);
        countLabel.setForeground(UITheme.TEXT_SECONDARY);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        left.add(title);
        left.add(Box.createHorizontalStrut(12));
        left.add(countLabel);
        header.add(left, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        JButton newBtn       = UITheme.primaryButton("+ New Valuation");
        JButton exportPdfBtn = UITheme.secondaryButton("⬇ Export PDF");
        JButton exportCsvBtn = UITheme.secondaryButton("⬇ Export CSV");
        JButton deleteBtn    = UITheme.dangerButton("Delete");
        JButton refreshBtn   = UITheme.secondaryButton("↻ Refresh");

        // Disable export/delete until row selected
        exportPdfBtn.setEnabled(false);
        deleteBtn.setEnabled(false);

        table = new JTable(); // temp — rebuilt in buildTable
        newBtn.addActionListener(e -> openForm());
        deleteBtn.addActionListener(e -> deleteSelected());
        exportPdfBtn.addActionListener(e -> exportPDF());
        exportCsvBtn.addActionListener(e -> {
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            new Thread(() -> {
                controller.exportCSV();
                SwingUtilities.invokeLater(() -> {
                    setCursor(Cursor.getDefaultCursor());
                    Toast.show(SwingUtilities.getWindowAncestor(this),
                        "CSV exported to Downloads.", Toast.Type.SUCCESS);
                });
            }).start();
        });
        refreshBtn.addActionListener(e -> refresh());

        actions.add(refreshBtn);
        actions.add(exportCsvBtn);
        actions.add(exportPdfBtn);
        actions.add(deleteBtn);
        actions.add(newBtn);
        header.add(actions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Store refs for enabling/disabling
        putClientProperty("exportPdfBtn", exportPdfBtn);
        putClientProperty("deleteBtn", deleteBtn);
    }

    private void buildTable() {
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);

        AlternatingRowRenderer def = new AlternatingRowRenderer();
        for (int i = 0; i < COLUMNS.length; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(def);
        }
        // Market condition column (7) gets status colour
        table.getColumnModel().getColumn(7).setCellRenderer(new StatusCellRenderer());

        // Enable buttons on selection
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean sel = table.getSelectedRow() >= 0;
                JButton pdf = (JButton) getClientProperty("exportPdfBtn");
                JButton del = (JButton) getClientProperty("deleteBtn");
                if (pdf != null) pdf.setEnabled(sel);
                if (del != null) del.setEnabled(sel);
            }
        });

        // Right-click context menu
        JPopupMenu popup = new JPopupMenu();
        JMenuItem delItem = new JMenuItem("🗑  Delete");
        JMenuItem pdfItem = new JMenuItem("⬇  Export PDF");
        delItem.addActionListener(e -> deleteSelected());
        pdfItem.addActionListener(e -> exportPDF());
        popup.add(pdfItem);
        popup.addSeparator();
        popup.add(delItem);
        table.setComponentPopupMenu(popup);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));
        add(scroll, BorderLayout.CENTER);
    }

    public void refresh() {
        tableModel.setRowCount(0);
        countLabel.setText("Loading…");
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        new Thread(() -> {
            List<Valuation> list = controller.loadAll();
            SwingUtilities.invokeLater(() -> {
                setCursor(Cursor.getDefaultCursor());
                for (Valuation v : list) {
                    tableModel.addRow(new Object[]{
                        v.getId(),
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
                countLabel.setText(list.size() + " valuations");
            });
        }).start();
    }

    private void openForm() {
        openForm(null);
    }

    private void openForm(Property p) {
        ValuationFormDialog dlg = new ValuationFormDialog(
            (JFrame) SwingUtilities.getWindowAncestor(this), p);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            refresh();
            Toast.show(SwingUtilities.getWindowAncestor(this),
                "Valuation saved.", Toast.Type.SUCCESS);
        }
    }

    public void initiateValuation(Property p) {
        SwingUtilities.invokeLater(() -> openForm(p));
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int modelRow = table.convertRowIndexToModel(row);
        long id = (Long) tableModel.getValueAt(modelRow, 0);

        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete this valuation?", "Confirm Delete", JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new Thread(() -> {
            boolean ok = controller.delete(id);
            SwingUtilities.invokeLater(() -> {
                setCursor(Cursor.getDefaultCursor());
                if (ok) {
                    refresh();
                    Toast.show(SwingUtilities.getWindowAncestor(this),
                        "Valuation deleted.", Toast.Type.INFO);
                }
            });
        }).start();
    }

    private void exportPDF() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int modelRow = table.convertRowIndexToModel(row);
        long valuationId = (Long) tableModel.getValueAt(modelRow, 0);

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new Thread(() -> {
            List<Valuation> all = controller.loadAll();
            all.stream()
               .filter(v -> v.getId().equals(valuationId))
               .findFirst()
               .ifPresent(v -> {
                   if (v.getProperty() != null) {
                       controller.exportPDF(v.getProperty().getId());
                   }
               });
            SwingUtilities.invokeLater(() -> {
                setCursor(Cursor.getDefaultCursor());
                Toast.show(SwingUtilities.getWindowAncestor(this),
                    "PDF exported to Downloads.", Toast.Type.SUCCESS);
            });
        }).start();
    }
}
