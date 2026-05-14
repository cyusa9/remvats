package rw.ac.auca.realestate.view;

import rw.ac.auca.realestate.client.Toast;
import rw.ac.auca.realestate.client.UITheme;
import rw.ac.auca.realestate.controller.PropertyController;
import rw.ac.auca.realestate.entity.Property;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;

public class PropertyPanel extends JPanel {

    private final PropertyController controller = new PropertyController();

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> typeFilter;
    private JLabel imageLabel;
    private JLabel imageCaption;
    private JLabel countLabel;

    private static final String[] COLUMNS = {
        "ID", "Address", "City", "Type", "Area (m²)", "Beds", "Status", "Listed"
    };

    public PropertyPanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(UITheme.BG_PAGE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        buildHeader();
        buildSearchBar();
        buildMainArea();
        refresh();
    }

    // ─────────────────────────────────────────────────────────────────────

    private void buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JLabel title = new JLabel("Properties");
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

        JButton newBtn     = UITheme.primaryButton("+ New Property");
        JButton refreshBtn = UITheme.secondaryButton("↻ Refresh");

        newBtn.addActionListener(e -> openForm(null));
        refreshBtn.addActionListener(e -> refresh());

        actions.add(refreshBtn);
        actions.add(newBtn);        header.add(actions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
    }

    private void buildSearchBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        bar.setBackground(UITheme.BG_CARD);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1),
            BorderFactory.createEmptyBorder(0, 8, 0, 8)
        ));

        searchField = new JTextField(20);
        searchField.setFont(UITheme.FONT_BODY);
        searchField.setToolTipText("Search by city or address…");
        searchField.putClientProperty("JTextField.placeholderText", "Search by city or address…");

        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyLocalFilter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { applyLocalFilter(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { applyLocalFilter(); }
        });

        typeFilter = new JComboBox<>(new String[]{"All Types", "APARTMENT", "HOUSE", "COMMERCIAL", "PLOT"});
        typeFilter.setFont(UITheme.FONT_BODY);
        typeFilter.addActionListener(e -> applyLocalFilter());

        JButton searchBtn = UITheme.primaryButton("Deep Search");
        JButton clearBtn  = UITheme.secondaryButton("Clear");

        searchBtn.addActionListener(e -> search()); // Keep deep search as an option
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            typeFilter.setSelectedIndex(0);
            applyLocalFilter();
        });

        bar.add(new JLabel("Quick Filter:"));
        bar.add(searchField);
        bar.add(new JLabel("Type:"));
        bar.add(typeFilter);
        bar.add(searchBtn);
        bar.add(clearBtn);

        add(bar, BorderLayout.CENTER);
    }

    private void buildMainArea() {
        // ── Table ─────────────────────────────────────────────────────────
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) {
                return c == 0 ? Long.class : String.class;
            }
        };

        table = new JTable(tableModel);
        UITheme.styleTable(table);

        // Alternating rows
        AlternatingRowRenderer defRenderer = new AlternatingRowRenderer();
        for (int i = 0; i < COLUMNS.length; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(defRenderer);
        }
        // Status column (index 6) gets colour badge
        table.getColumnModel().getColumn(6).setCellRenderer(new StatusCellRenderer());

        // Column widths
        int[] widths = {50, 260, 100, 100, 80, 50, 90, 100};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        // Double-click → edit
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    Property p = getSelectedProperty();
                    if (p != null) openForm(p);
                }
            }
        });

        // Right-click context menu
        JPopupMenu popup = new JPopupMenu();
        JMenuItem valuateItem = new JMenuItem("⚖  Valuate Now");
        JMenuItem editItem    = new JMenuItem("✏  Edit");
        JMenuItem deleteItem  = new JMenuItem("🗑  Delete");

        valuateItem.addActionListener(e -> valuateSelected());
        editItem.addActionListener(e -> { Property p = getSelectedProperty(); if (p != null) openForm(p); });
        deleteItem.addActionListener(e -> deleteSelected());

        popup.add(valuateItem);
        popup.addSeparator();
        popup.add(editItem);
        popup.addSeparator();
        popup.add(deleteItem);
        table.setComponentPopupMenu(popup);

        // Image preview on selection
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadImagePreview();
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));

        // Initialise sorter for real-time filtering
        javax.swing.table.TableRowSorter<javax.swing.table.TableModel> sorter = new javax.swing.table.TableRowSorter<>(table.getModel());
        table.setRowSorter(sorter);

        // ── Image preview panel ───────────────────────────────────────────
        JPanel previewPanel = new JPanel(new BorderLayout(0, 8));
        previewPanel.setPreferredSize(new Dimension(240, 0));
        previewPanel.setBackground(UITheme.BG_CARD);
        previewPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JLabel previewTitle = new JLabel("Property Photo");
        previewTitle.setFont(UITheme.FONT_BOLD);
        previewTitle.setForeground(UITheme.TEXT_PRIMARY);
        previewPanel.add(previewTitle, BorderLayout.NORTH);

        imageLabel = new JLabel("Select a row to preview", SwingConstants.CENTER);
        imageLabel.setFont(UITheme.FONT_SMALL);
        imageLabel.setForeground(UITheme.TEXT_SECONDARY);
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setVerticalAlignment(SwingConstants.CENTER);
        imageLabel.setBackground(UITheme.BG_PAGE);
        imageLabel.setOpaque(true);
        previewPanel.add(imageLabel, BorderLayout.CENTER);

        imageCaption = new JLabel("", SwingConstants.CENTER);
        imageCaption.setFont(UITheme.FONT_SMALL);
        imageCaption.setForeground(UITheme.TEXT_SECONDARY);
        previewPanel.add(imageCaption, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scroll, previewPanel);
        split.setResizeWeight(0.83);
        split.setDividerSize(4);
        split.setBorder(null);

        add(split, BorderLayout.SOUTH);
        split.setPreferredSize(new Dimension(0, 560));
    }

    // ─────────────────────────────────────────────────────────────────────
    //  Actions
    // ─────────────────────────────────────────────────────────────────────

    public void refresh() {
        tableModel.setRowCount(0);
        countLabel.setText("Loading…");
        imageLabel.setIcon(null);
        imageLabel.setText("Select a row to preview");
        imageCaption.setText("");
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        new Thread(() -> {
            List<Property> list = controller.loadAll();
            SwingUtilities.invokeLater(() -> {
                setCursor(Cursor.getDefaultCursor());
                for (Property p : list) {
                    tableModel.addRow(new Object[]{
                        p.getId(), p.getAddress(), p.getCity(),
                        p.getPropertyType(), p.getAreaM2(),
                        p.getBedrooms() != null ? p.getBedrooms() : "—",
                        p.getStatus(), p.getListedDate()
                    });
                }
                countLabel.setText(list.size() + " properties");
            });
        }).start();
    }

    private void search() {
        String city = searchField.getText().trim();
        String type = "All Types".equals(typeFilter.getSelectedItem()) ? null
                      : (String) typeFilter.getSelectedItem();
        tableModel.setRowCount(0);
        countLabel.setText("Searching…");
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        new Thread(() -> {
            List<Property> list = controller.search(city.isEmpty() ? null : city, type);
            SwingUtilities.invokeLater(() -> {
                setCursor(Cursor.getDefaultCursor());
                for (Property p : list) {
                    tableModel.addRow(new Object[]{
                        p.getId(), p.getAddress(), p.getCity(),
                        p.getPropertyType(), p.getAreaM2(),
                        p.getBedrooms() != null ? p.getBedrooms() : "—",
                        p.getStatus(), p.getListedDate()
                    });
                }
                countLabel.setText(list.size() + " results");
            });
        }).start();
    }

    private void openForm(Property property) {
        PropertyFormDialog dlg = new PropertyFormDialog(
            (JFrame) SwingUtilities.getWindowAncestor(this), property);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            refresh();
            Toast.show(SwingUtilities.getWindowAncestor(this),
                property == null ? "Property created." : "Property updated.",
                Toast.Type.SUCCESS);
        }
    }

    private void deleteSelected() {
        Property p = getSelectedProperty();
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Select a property first.",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
            "<html>Delete property at<br><b>" + p.getAddress() + "</b>?</html>",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new Thread(() -> {
            rw.ac.auca.realestate.client.Result<Void> res = controller.delete(p.getId());
            SwingUtilities.invokeLater(() -> {
                setCursor(Cursor.getDefaultCursor());
                if (res.isSuccess()) {
                    refresh();
                    Toast.show(SwingUtilities.getWindowAncestor(this),
                        "Property deleted.", Toast.Type.INFO);
                } else {
                    JOptionPane.showMessageDialog(this, res.getError(), "Delete Failed", JOptionPane.ERROR_MESSAGE);
                }
            });
        }).start();
    }

    private void valuateSelected() {
        Property p = getSelectedProperty();
        if (p == null) return;

        MainFrame main = (MainFrame) SwingUtilities.getWindowAncestor(this);
        main.showPanel(MainFrame.VALUATIONS);
        
        ValuationPanel valPanel = (ValuationPanel) main.getPanel(MainFrame.VALUATIONS);
        if (valPanel != null) {
            valPanel.initiateValuation(p);
        }
    }

    private void loadImagePreview() {
        int row = table.getSelectedRow();
        if (row < 0) {
            imageLabel.setIcon(null);
            imageLabel.setText("Select a row to preview");
            imageCaption.setText("");
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        long id = (Long) tableModel.getValueAt(modelRow, 0);
        String address = (String) tableModel.getValueAt(modelRow, 1);

        new Thread(() -> {
            Property p = controller.findById(id);
            if (p == null || p.getImagePath() == null) {
                SwingUtilities.invokeLater(() -> {
                    imageLabel.setIcon(null);
                    imageLabel.setText("No photo available");
                    imageCaption.setText("");
                });
                return;
            }
            try {
                File f = new File(p.getImagePath());
                if (!f.exists()) {
                    SwingUtilities.invokeLater(() -> {
                        imageLabel.setIcon(null);
                        imageLabel.setText("Photo not found");
                    });
                    return;
                }
                BufferedImage img = ImageIO.read(f);
                Image scaled = img.getScaledInstance(216, 162, Image.SCALE_SMOOTH);
                SwingUtilities.invokeLater(() -> {
                    imageLabel.setIcon(new ImageIcon(scaled));
                    imageLabel.setText("");
                    imageCaption.setText("<html><center>" + address + "</center></html>");
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    imageLabel.setIcon(null);
                    imageLabel.setText("Could not load photo");
                });
            }
        }).start();
    }

    private void applyLocalFilter() {
        @SuppressWarnings("unchecked")
        javax.swing.table.TableRowSorter<javax.swing.table.TableModel> sorter =
            (javax.swing.table.TableRowSorter<javax.swing.table.TableModel>) table.getRowSorter();

        String text = searchField.getText().trim().toLowerCase();
        String type = (String) typeFilter.getSelectedItem();

        if (text.isEmpty() && "All Types".equals(type)) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(new RowFilter<javax.swing.table.TableModel, Integer>() {
                @Override
                public boolean include(Entry<? extends javax.swing.table.TableModel, ? extends Integer> entry) {
                    String address = entry.getStringValue(1).toLowerCase();
                    String city    = entry.getStringValue(2).toLowerCase();
                    String pType   = entry.getStringValue(3);

                    boolean matchesText = address.contains(text) || city.contains(text);
                    boolean matchesType = "All Types".equals(type) || type.equals(pType);

                    return matchesText && matchesType;
                }
            });
        }
        countLabel.setText(table.getRowCount() + " visible");
    }

    private Property getSelectedProperty() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        int modelRow = table.convertRowIndexToModel(row);
        long id = (Long) tableModel.getValueAt(modelRow, 0);
        return controller.findById(id);
    }
}
