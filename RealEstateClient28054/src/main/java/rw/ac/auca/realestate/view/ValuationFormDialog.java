package rw.ac.auca.realestate.view;

import rw.ac.auca.realestate.client.UITheme;
import rw.ac.auca.realestate.controller.AgentController;
import rw.ac.auca.realestate.controller.PropertyController;
import rw.ac.auca.realestate.controller.ValuationController;
import rw.ac.auca.realestate.entity.Agent;
import rw.ac.auca.realestate.entity.Property;
import rw.ac.auca.realestate.entity.Valuation;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class ValuationFormDialog extends JDialog {

    private final ValuationController controller         = new ValuationController();
    private final PropertyController  propertyController = new PropertyController();
    private final AgentController     agentController    = new AgentController();

    private boolean saved = false;

    private JComboBox<Property> propertyCombo;
    private JComboBox<Agent>    agentCombo;
    private JTextField priceField;
    private JLabel priceErr;
    private JComboBox<String> methodCombo, marketCombo;
    private JTextField dateField;
    private JLabel dateErr;
    private JTextArea notesArea;

    private JButton saveBtn, cancelBtn;

    public ValuationFormDialog(JFrame parent) {
        this(parent, null);
    }

    public ValuationFormDialog(JFrame parent, Property preselected) {
        super(parent, "New Valuation", true);
        setSize(520, 520);
        setLocationRelativeTo(parent);
        setResizable(false);
        buildUI();
        
        if (preselected != null) {
            for (int i = 0; i < propertyCombo.getItemCount(); i++) {
                if (propertyCombo.getItemAt(i).getId().equals(preselected.getId())) {
                    propertyCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_PAGE);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setPreferredSize(new Dimension(0, 52));
        header.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        JLabel title = new JLabel("New Valuation");
        title.setFont(UITheme.FONT_HEADING);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        root.add(header, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(UITheme.BG_CARD);
        form.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        List<Property> properties = propertyController.loadAll();
        List<Agent>    agents     = agentController.loadAll();

        propertyCombo = new JComboBox<>(properties.toArray(new Property[0]));
        agentCombo    = new JComboBox<>(agents.toArray(new Agent[0]));
        propertyCombo.setFont(UITheme.FONT_BODY);
        agentCombo.setFont(UITheme.FONT_BODY);

        priceField  = styledField("0");
        dateField   = styledField(LocalDate.now().toString());
        priceErr    = errLabel();
        dateErr     = errLabel();

        methodCombo = styledCombo("COMPARATIVE", "INCOME", "COST", "AUTOMATED");
        marketCombo = styledCombo("NORMAL", "HOT", "SLOW");

        notesArea = new JTextArea(3, 20);
        notesArea.setFont(UITheme.FONT_BODY);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        JScrollPane notesScroll = new JScrollPane(notesArea);
        notesScroll.setBorder(UITheme.fieldBorder());

        addRow(form, "Property *",          propertyCombo, null);
        addRow(form, "Agent *",             agentCombo,    null);
        addRow(form, "Estimated Price (RWF) *", priceField, priceErr);
        addRow(form, "Valuation Method",    methodCombo,   null);
        addRow(form, "Market Condition",    marketCombo,   null);
        addRow(form, "Date (YYYY-MM-DD) *", dateField,     dateErr);
        addRow(form, "Notes",               notesScroll,   null);

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        root.add(scroll, BorderLayout.CENTER);

        // Buttons
        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        btnBar.setBackground(UITheme.BG_PAGE);
        btnBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));
        cancelBtn = UITheme.secondaryButton("Cancel");
        saveBtn   = UITheme.primaryButton("Save Valuation");
        cancelBtn.addActionListener(e -> dispose());
        saveBtn.addActionListener(e -> save());
        getRootPane().setDefaultButton(saveBtn);
        btnBar.add(cancelBtn); btnBar.add(saveBtn);
        root.add(btnBar, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void addRow(JPanel form, String label, JComponent field, JLabel errLbl) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.FONT_BOLD);
        lbl.setForeground(UITheme.TEXT_PRIMARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(lbl);
        form.add(Box.createVerticalStrut(4));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, field instanceof JScrollPane ? 80 : 36));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(field);
        if (errLbl != null) { errLbl.setAlignmentX(Component.LEFT_ALIGNMENT); form.add(errLbl); }
        form.add(Box.createVerticalStrut(10));
    }

    private void save() {
        boolean valid = true;
        Property prop = (Property) propertyCombo.getSelectedItem();
        Agent    agent = (Agent) agentCombo.getSelectedItem();

        if (prop == null || agent == null) {
            JOptionPane.showMessageDialog(this, "Property and Agent are required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double price = 0;
        try {
            price = Double.parseDouble(priceField.getText().trim());
            if (price <= 0) throw new NumberFormatException();
            priceField.setBorder(UITheme.fieldBorderValid()); priceErr.setText(" ");
        } catch (NumberFormatException e) {
            priceField.setBorder(UITheme.fieldBorderInvalid());
            priceErr.setText("Price must be a positive number.");
            valid = false;
        }

        LocalDate date = null;
        try {
            date = LocalDate.parse(dateField.getText().trim());
            if (date.isAfter(LocalDate.now())) throw new Exception("future");
            dateField.setBorder(UITheme.fieldBorderValid()); dateErr.setText(" ");
        } catch (Exception e) {
            dateField.setBorder(UITheme.fieldBorderInvalid());
            dateErr.setText("Date must be YYYY-MM-DD and not in the future.");
            valid = false;
        }

        if (!valid) return;

        Valuation v = new Valuation(prop, agent, price, (String) methodCombo.getSelectedItem(), date);
        v.setMarketCondition((String) marketCombo.getSelectedItem());
        v.setNotes(notesArea.getText().trim());

        saveBtn.setEnabled(false);
        cancelBtn.setEnabled(false);
        saveBtn.setText("Saving…");
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        new Thread(() -> {
            boolean ok = controller.add(v);
            SwingUtilities.invokeLater(() -> {
                setCursor(Cursor.getDefaultCursor());
                if (ok) {
                    saved = true;
                    dispose();
                } else {
                    saveBtn.setEnabled(true);
                    cancelBtn.setEnabled(true);
                    saveBtn.setText("Save Valuation");
                    JOptionPane.showMessageDialog(this, "Server rejected valuation. Check if property is already sold.", "Save Failed", JOptionPane.ERROR_MESSAGE);
                }
            });
        }).start();
    }

    public boolean isSaved() { return saved; }

    private JTextField styledField(String text) {
        JTextField f = new JTextField(text);
        f.setFont(UITheme.FONT_BODY);
        f.setBorder(UITheme.fieldBorder());
        return f;
    }

    private JComboBox<String> styledCombo(String... items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(UITheme.FONT_BODY);
        return cb;
    }

    private JLabel errLabel() {
        JLabel l = new JLabel(" ");
        l.setFont(UITheme.FONT_SMALL);
        l.setForeground(UITheme.DANGER);
        return l;
    }
}
