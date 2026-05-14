package rw.ac.auca.realestate.view;

import rw.ac.auca.realestate.client.UITheme;
import rw.ac.auca.realestate.controller.AgentController;
import rw.ac.auca.realestate.entity.Agent;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class AgentFormDialog extends JDialog {

    private final AgentController controller = new AgentController();
    private final Agent agent;
    private boolean saved = false;

    private JTextField nameField, emailField, phoneField, licenseField, agencyField, hireDateField;
    private JLabel nameErr, emailErr, dateErr;
    private JComboBox<String> specCombo;

    public AgentFormDialog(JFrame parent, Agent agent) {
        super(parent, agent == null ? "New Agent" : "Edit Agent", true);
        this.agent = agent;
        setSize(500, 520);
        setLocationRelativeTo(parent);
        setResizable(false);
        buildUI();
        if (agent != null) populateFields();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_PAGE);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setPreferredSize(new Dimension(0, 52));
        header.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        JLabel title = new JLabel(agent == null ? "New Agent" : "Edit Agent");
        title.setFont(UITheme.FONT_HEADING);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        root.add(header, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(UITheme.BG_CARD);
        form.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        nameField     = styledField();
        emailField    = styledField();
        phoneField    = styledField();
        licenseField  = styledField();
        agencyField   = styledField();
        agencyField.setText("Rwanda Realty Hub");
        hireDateField = styledField();
        hireDateField.setText(LocalDate.now().toString());
        specCombo     = styledCombo("RESIDENTIAL", "COMMERCIAL", "LAND");

        nameErr  = errLabel();
        emailErr = errLabel();
        dateErr  = errLabel();

        addRow(form, "Full Name *",              nameField,     nameErr);
        addRow(form, "Email *",                  emailField,    emailErr);
        addRow(form, "Phone",                    phoneField,    null);
        addRow(form, "License (RW-YYYY-XXXXX)",  licenseField,  null);
        addRow(form, "Agency",                   agencyField,   null);
        addRow(form, "Specialisation",           specCombo,     null);
        addRow(form, "Hire Date (YYYY-MM-DD)",   hireDateField, dateErr);

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        root.add(scroll, BorderLayout.CENTER);

        // Buttons
        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        btnBar.setBackground(UITheme.BG_PAGE);
        btnBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));
        JButton cancelBtn = UITheme.secondaryButton("Cancel");
        JButton saveBtn   = UITheme.primaryButton(agent == null ? "Create Agent" : "Save Changes");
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
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(field);
        if (errLbl != null) { errLbl.setAlignmentX(Component.LEFT_ALIGNMENT); form.add(errLbl); }
        form.add(Box.createVerticalStrut(10));
    }

    private void populateFields() {
        nameField.setText(agent.getFullName());
        emailField.setText(agent.getEmail());
        phoneField.setText(agent.getPhone() != null ? agent.getPhone() : "");
        licenseField.setText(agent.getLicenseNumber() != null ? agent.getLicenseNumber() : "");
        agencyField.setText(agent.getAgencyName() != null ? agent.getAgencyName() : "");
        if (agent.getSpecialisation() != null) specCombo.setSelectedItem(agent.getSpecialisation());
        if (agent.getHireDate() != null) hireDateField.setText(agent.getHireDate().toString());
    }

    private void save() {
        boolean valid = true;
        String name  = nameField.getText().trim();
        String email = emailField.getText().trim();

        if (name.isEmpty()) {
            nameField.setBorder(UITheme.fieldBorderInvalid());
            nameErr.setText("Full name is required.");
            valid = false;
        } else { nameField.setBorder(UITheme.fieldBorderValid()); nameErr.setText(" "); }

        if (email.isEmpty()) {
            emailField.setBorder(UITheme.fieldBorderInvalid());
            emailErr.setText("Email is required.");
            valid = false;
        } else { emailField.setBorder(UITheme.fieldBorderValid()); emailErr.setText(" "); }

        LocalDate hireDate = null;
        try {
            hireDate = LocalDate.parse(hireDateField.getText().trim());
            hireDateField.setBorder(UITheme.fieldBorderValid()); dateErr.setText(" ");
        } catch (Exception e) {
            hireDateField.setBorder(UITheme.fieldBorderInvalid());
            dateErr.setText("Date must be YYYY-MM-DD.");
            valid = false;
        }

        if (!valid) return;

        Agent a = agent != null ? agent : new Agent();
        a.setFullName(name); a.setEmail(email);
        a.setPhone(phoneField.getText().trim());
        a.setLicenseNumber(licenseField.getText().trim().isEmpty() ? null : licenseField.getText().trim());
        a.setAgencyName(agencyField.getText().trim());
        a.setSpecialisation((String) specCombo.getSelectedItem());
        a.setHireDate(hireDate);

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new Thread(() -> {
            boolean ok = agent == null ? controller.add(a) : controller.update(a);
            SwingUtilities.invokeLater(() -> {
                setCursor(Cursor.getDefaultCursor());
                if (ok) { saved = true; dispose(); }
            });
        }).start();
    }

    public boolean isSaved() { return saved; }

    private JTextField styledField() {
        JTextField f = new JTextField();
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
