package rw.ac.auca.realestate.view;

import rw.ac.auca.realestate.client.Toast;
import rw.ac.auca.realestate.client.UITheme;
import rw.ac.auca.realestate.controller.UserController;
import rw.ac.auca.realestate.entity.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class UserPanel extends JPanel {

    private final UserController controller = new UserController();

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JLabel countLabel;

    private static final String[] COLUMNS = {"ID", "Username", "Role", "Verified", "Active"};

    public UserPanel() {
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

        JLabel title = new JLabel("User Management");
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

        JButton newBtn      = UITheme.primaryButton("+ New User");
        JButton resetPwdBtn = UITheme.secondaryButton("🔑 Reset Password");
        JButton deactBtn    = UITheme.dangerButton("Deactivate");
        JButton refreshBtn  = UITheme.secondaryButton("↻ Refresh");

        resetPwdBtn.setEnabled(false);
        deactBtn.setEnabled(false);

        newBtn.addActionListener(e -> openForm());
        resetPwdBtn.addActionListener(e -> resetPassword());
        deactBtn.addActionListener(e -> deactivateSelected());
        refreshBtn.addActionListener(e -> refresh());

        actions.add(refreshBtn);
        actions.add(deactBtn);
        actions.add(resetPwdBtn);
        actions.add(newBtn);
        header.add(actions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        putClientProperty("resetPwdBtn", resetPwdBtn);
        putClientProperty("deactBtn",    deactBtn);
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
        searchField.setToolTipText("Search by username or role…");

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
        // Role column (2) — colour-coded
        table.getColumnModel().getColumn(2).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setFont(UITheme.FONT_SMALL);
                setForeground(Color.WHITE);
                setOpaque(true);
                if (!sel) setBackground("ADMIN".equals(v) ? UITheme.PRIMARY : UITheme.SUCCESS);
                setHorizontalAlignment(SwingConstants.CENTER);
                return this;
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean sel = table.getSelectedRow() >= 0;
                ((JButton) getClientProperty("resetPwdBtn")).setEnabled(sel);
                ((JButton) getClientProperty("deactBtn")).setEnabled(sel);
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));

        // Initialise sorter for real-time filtering
        javax.swing.table.TableRowSorter<javax.swing.table.TableModel> sorter = new javax.swing.table.TableRowSorter<>(table.getModel());
        table.setRowSorter(sorter);

        add(scroll, BorderLayout.SOUTH);
        scroll.setPreferredSize(new Dimension(0, 500));
    }

    public void refresh() {
        tableModel.setRowCount(0);
        countLabel.setText("Loading…");
        new Thread(() -> {
            List<User> list = controller.loadAll();
            SwingUtilities.invokeLater(() -> {
                for (User u : list) {
                    tableModel.addRow(new Object[]{
                        u.getId(), u.getUsername(), u.getRole(),
                        u.getVerified() ? "✓" : "✗",
                        u.getActive()   ? "Active" : "Inactive"
                    });
                }
                countLabel.setText(list.size() + " users");
            });
        }).start();
    }

    private void openForm() {
        UserFormDialog dlg = new UserFormDialog((JFrame) SwingUtilities.getWindowAncestor(this));
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            refresh();
            Toast.show(SwingUtilities.getWindowAncestor(this), "User created.", Toast.Type.SUCCESS);
        }
    }

    private void resetPassword() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int modelRow = table.convertRowIndexToModel(row);
        long userId   = (Long) tableModel.getValueAt(modelRow, 0);
        String uname  = (String) tableModel.getValueAt(modelRow, 1);

        JPasswordField pwdField = new JPasswordField(20);
        int result = JOptionPane.showConfirmDialog(this, pwdField,
            "New password for " + uname + ":", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;
        String newPwd = new String(pwdField.getPassword());
        if (newPwd.isEmpty()) return;

        new Thread(() -> {
            boolean ok = controller.resetPassword(userId, newPwd);
            if (ok) SwingUtilities.invokeLater(() ->
                Toast.show(SwingUtilities.getWindowAncestor(this), "Password reset.", Toast.Type.SUCCESS));
        }).start();
    }

    private void deactivateSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int modelRow = table.convertRowIndexToModel(row);
        long userId  = (Long) tableModel.getValueAt(modelRow, 0);
        String uname = (String) tableModel.getValueAt(modelRow, 1);

        int c = JOptionPane.showConfirmDialog(this,
            "Deactivate user '" + uname + "'?", "Confirm",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (c != JOptionPane.YES_OPTION) return;

        new Thread(() -> {
            boolean ok = controller.deactivate(userId);
            if (ok) SwingUtilities.invokeLater(() -> {
                refresh();
                Toast.show(SwingUtilities.getWindowAncestor(this), "User deactivated.", Toast.Type.INFO);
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
}
