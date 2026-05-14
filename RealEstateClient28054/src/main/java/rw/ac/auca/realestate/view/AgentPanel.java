package rw.ac.auca.realestate.view;

import rw.ac.auca.realestate.client.Toast;
import rw.ac.auca.realestate.client.UITheme;
import rw.ac.auca.realestate.controller.AgentController;
import rw.ac.auca.realestate.controller.PropertyController;
import rw.ac.auca.realestate.entity.Agent;
import rw.ac.auca.realestate.entity.Property;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AgentPanel extends JPanel {

    private final AgentController    controller         = new AgentController();
    private final PropertyController propertyController = new PropertyController();

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JLabel countLabel;

    private static final String[] COLUMNS = {
        "ID", "Full Name", "Email", "License", "Agency", "Specialisation", "Hire Date"
    };

    public AgentPanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(UITheme.BG_PAGE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        buildHeader();
        buildSearchBar();
        buildTable();
        refresh();
    }

    private void buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JLabel title = new JLabel("Agents");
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

        JButton newBtn    = UITheme.primaryButton("+ New Agent");
        JButton editBtn   = UITheme.secondaryButton("✏ Edit");
        JButton assignBtn = UITheme.secondaryButton("🔗 Assign");
        JButton deactBtn  = UITheme.dangerButton("Deactivate");
        JButton refreshBtn = UITheme.secondaryButton("↻ Refresh");

        editBtn.setEnabled(false);
        assignBtn.setEnabled(false);
        deactBtn.setEnabled(false);

        newBtn.addActionListener(e -> openForm(null));
        editBtn.addActionListener(e -> { Agent a = getSelectedAgent(); if (a != null) openForm(a); });
        assignBtn.addActionListener(e -> assignToProperty());
        deactBtn.addActionListener(e -> deactivateSelected());
        refreshBtn.addActionListener(e -> refresh());

        actions.add(refreshBtn);
        actions.add(deactBtn);
        actions.add(assignBtn);
        actions.add(editBtn);
        actions.add(newBtn);
        header.add(actions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        putClientProperty("editBtn",   editBtn);
        putClientProperty("assignBtn", assignBtn);
        putClientProperty("deactBtn",  deactBtn);
    }

    private void buildSearchBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        bar.setBackground(UITheme.BG_CARD);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1),
            BorderFactory.createEmptyBorder(0, 8, 0, 8)
        ));

        searchField = new JTextField(25);
        searchField.setFont(UITheme.FONT_BODY);
        searchField.setToolTipText("Search by name, email or agency…");

        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyLocalFilter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { applyLocalFilter(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { applyLocalFilter(); }
        });

        JButton clearBtn = UITheme.secondaryButton("Clear");
        clearBtn.addActionListener(e -> { searchField.setText(""); applyLocalFilter(); });

        bar.add(new JLabel("Quick Filter:"));
        bar.add(searchField);
        bar.add(clearBtn);

        add(bar, BorderLayout.CENTER);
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

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean sel = table.getSelectedRow() >= 0;
                ((JButton) getClientProperty("editBtn")).setEnabled(sel);
                ((JButton) getClientProperty("assignBtn")).setEnabled(sel);
                ((JButton) getClientProperty("deactBtn")).setEnabled(sel);
            }
        });

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) { Agent a = getSelectedAgent(); if (a != null) openForm(a); }
            }
        });

        JPopupMenu popup = new JPopupMenu();
        JMenuItem editItem   = new JMenuItem("✏  Edit");
        JMenuItem assignItem = new JMenuItem("🔗  Assign to Property");
        JMenuItem deactItem  = new JMenuItem("⛔  Deactivate");
        editItem.addActionListener(e -> { Agent a = getSelectedAgent(); if (a != null) openForm(a); });
        assignItem.addActionListener(e -> assignToProperty());
        deactItem.addActionListener(e -> deactivateSelected());
        popup.add(editItem);
        popup.add(assignItem);
        popup.addSeparator();
        popup.add(deactItem);
        table.setComponentPopupMenu(popup);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));

        // Initialise sorter for real-time filtering
        javax.swing.table.TableRowSorter<javax.swing.table.TableModel> sorter = new javax.swing.table.TableRowSorter<>(table.getModel());
        table.setRowSorter(sorter);

        add(scroll, BorderLayout.SOUTH); // Change to SOUTH to accommodate search bar in CENTER or NORTH
        scroll.setPreferredSize(new Dimension(0, 500));
    }

    public void refresh() {
        tableModel.setRowCount(0);
        countLabel.setText("Loading…");
        new Thread(() -> {
            List<Agent> list = controller.loadAll();
            SwingUtilities.invokeLater(() -> {
                for (Agent a : list) {
                    tableModel.addRow(new Object[]{
                        a.getId(), a.getFullName(), a.getEmail(),
                        a.getLicenseNumber(), a.getAgencyName(),
                        a.getSpecialisation(), a.getHireDate()
                    });
                }
                countLabel.setText(list.size() + " agents");
            });
        }).start();
    }

    private void openForm(Agent agent) {
        AgentFormDialog dlg = new AgentFormDialog(
            (JFrame) SwingUtilities.getWindowAncestor(this), agent);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            refresh();
            Toast.show(SwingUtilities.getWindowAncestor(this),
                agent == null ? "Agent created." : "Agent updated.", Toast.Type.SUCCESS);
        }
    }

    private void assignToProperty() {
        Agent agent = getSelectedAgent();
        if (agent == null) return;
        List<Property> properties = propertyController.loadAll();
        if (properties.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No properties available.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Property selected = (Property) JOptionPane.showInputDialog(this,
            "Assign " + agent.getFullName() + " to:", "Assign to Property",
            JOptionPane.QUESTION_MESSAGE, null, properties.toArray(), properties.get(0));
        if (selected == null) return;
        final long aid = agent.getId(), pid = selected.getId();
        new Thread(() -> {
            boolean ok = controller.assignToProperty(aid, pid);
            if (ok) SwingUtilities.invokeLater(() ->
                Toast.show(SwingUtilities.getWindowAncestor(this), "Agent assigned.", Toast.Type.SUCCESS));
        }).start();
    }

    private void deactivateSelected() {
        Agent agent = getSelectedAgent();
        if (agent == null) return;
        int c = JOptionPane.showConfirmDialog(this,
            "Deactivate " + agent.getFullName() + "?", "Confirm",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (c != JOptionPane.YES_OPTION) return;
        new Thread(() -> {
            boolean ok = controller.deactivate(agent.getId());
            if (ok) SwingUtilities.invokeLater(() -> {
                refresh();
                Toast.show(SwingUtilities.getWindowAncestor(this), "Agent deactivated.", Toast.Type.INFO);
            });
        }).start();
    }

    private void applyLocalFilter() {
        @SuppressWarnings("unchecked")
        javax.swing.table.TableRowSorter<javax.swing.table.TableModel> sorter =
            (javax.swing.table.TableRowSorter<javax.swing.table.TableModel>) table.getRowSorter();

        String text = searchField.getText().trim().toLowerCase();
        if (text.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
        }
        countLabel.setText(table.getRowCount() + " visible");
    }

    private Agent getSelectedAgent() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        int modelRow = table.convertRowIndexToModel(row);
        long id = (Long) tableModel.getValueAt(modelRow, 0);
        return controller.findById(id);
    }
}
