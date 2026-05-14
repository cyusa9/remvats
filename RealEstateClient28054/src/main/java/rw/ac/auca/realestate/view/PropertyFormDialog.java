package rw.ac.auca.realestate.view;

import rw.ac.auca.realestate.client.UITheme;
import rw.ac.auca.realestate.controller.PropertyController;
import rw.ac.auca.realestate.entity.Property;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class PropertyFormDialog extends JDialog {

    private final PropertyController controller = new PropertyController();
    private final Property property;
    private boolean saved = false;

    private JTextField addressField, cityField, districtField, areaField, imagePathField;
    private JLabel addressErr, cityErr, areaErr;
    private JSpinner bedroomsSpinner, bathroomsSpinner;
    private JComboBox<String> typeCombo, statusCombo;
    private JButton saveBtn, cancelBtn;

    public PropertyFormDialog(JFrame parent, Property property) {
        super(parent, property == null ? "New Property" : "Edit Property", true);
        this.property = property;
        setSize(520, 560);
        setLocationRelativeTo(parent);
        setResizable(false);
        buildUI();
        if (property != null) populateFields();
        
        // Navigation Guard: check if dirty before closing
        setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent e) { cancel(); }
        });
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_PAGE);

        // ... (Header logic)
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setPreferredSize(new Dimension(0, 52));
        header.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        JLabel title = new JLabel(property == null ? "New Property" : "Edit Property");
        title.setFont(UITheme.FONT_HEADING);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        root.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(UITheme.BG_CARD);
        form.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        addressField  = styledField();
        cityField     = styledField();
        districtField = styledField();
        areaField     = styledField();
        areaField.setText("0.0");
        imagePathField = styledField();
        imagePathField.setEditable(false);

        typeCombo   = styledCombo("APARTMENT", "HOUSE", "COMMERCIAL", "PLOT");
        statusCombo = styledCombo("AVAILABLE", "SOLD", "RENTED");
        bedroomsSpinner  = new JSpinner(new SpinnerNumberModel(0, 0, 20, 1));
        bathroomsSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 10, 1));

        addressErr = errLabel();
        cityErr    = errLabel();
        areaErr    = errLabel();

        JButton browseBtn = UITheme.secondaryButton("Browse…");
        browseBtn.addActionListener(e -> {
            JFileChooser fc = new JFileChooser(".");
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
                imagePathField.setText(fc.getSelectedFile().getAbsolutePath());
        });
        JPanel imgRow = new JPanel(new BorderLayout(6, 0));
        imgRow.setOpaque(false);
        imgRow.add(imagePathField, BorderLayout.CENTER);
        imgRow.add(browseBtn, BorderLayout.EAST);

        addFormRow(form, "Address *",   addressField,    addressErr);
        addFormRow(form, "City *",      cityField,       cityErr);
        addFormRow(form, "District",    districtField,   null);
        addFormRow(form, "Type *",      typeCombo,       null);
        addFormRow(form, "Area m² *",   areaField,       areaErr);
        addFormRow(form, "Bedrooms",    bedroomsSpinner, null);
        addFormRow(form, "Bathrooms",   bathroomsSpinner,null);
        addFormRow(form, "Status",      statusCombo,     null);
        addFormRow(form, "Photo",       imgRow,          null);

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        root.add(scroll, BorderLayout.CENTER);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        btnBar.setBackground(UITheme.BG_PAGE);
        btnBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));
        cancelBtn = UITheme.secondaryButton("Cancel");
        saveBtn   = UITheme.primaryButton(property == null ? "Create Property" : "Save Changes");
        cancelBtn.addActionListener(e -> cancel());
        saveBtn.addActionListener(e -> save());
        getRootPane().setDefaultButton(saveBtn);
        btnBar.add(cancelBtn);
        btnBar.add(saveBtn);
        root.add(btnBar, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void cancel() {
        if (isDirty()) {
            int c = JOptionPane.showConfirmDialog(this, 
                "You have unsaved changes. Discard them?", "Confirm", 
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (c != JOptionPane.YES_OPTION) return;
        }
        dispose();
    }

    private boolean isDirty() {
        if (property == null) {
            return !addressField.getText().isEmpty() || !cityField.getText().isEmpty();
        }
        return !addressField.getText().equals(property.getAddress()) ||
               !cityField.getText().equals(property.getCity()) ||
               !areaField.getText().equals(String.valueOf(property.getAreaM2()));
    }

    private void save() {
        // ... (Validation logic stays similar)
        boolean valid = true;
        String address = addressField.getText().trim();
        String city    = cityField.getText().trim();

        if (address.isEmpty()) {
            addressField.setBorder(UITheme.fieldBorderInvalid());
            addressErr.setText("Address is required.");
            valid = false;
        } else { addressField.setBorder(UITheme.fieldBorderValid()); addressErr.setText(" "); }

        if (city.isEmpty()) {
            cityField.setBorder(UITheme.fieldBorderInvalid());
            cityErr.setText("City is required.");
            valid = false;
        } else { cityField.setBorder(UITheme.fieldBorderValid()); cityErr.setText(" "); }

        double area = 0;
        try {
            area = Double.parseDouble(areaField.getText().trim());
            if (area < 10.0) throw new NumberFormatException();
            areaField.setBorder(UITheme.fieldBorderValid()); areaErr.setText(" ");
        } catch (NumberFormatException e) {
            areaField.setBorder(UITheme.fieldBorderInvalid());
            areaErr.setText("Area must be a number ≥ 10 m².");
            valid = false;
        }

        if (!valid) return;

        Property p = property != null ? property : new Property();
        p.setAddress(address); p.setCity(city);
        p.setDistrict(districtField.getText().trim());
        p.setPropertyType((String) typeCombo.getSelectedItem());
        p.setAreaM2(area);
        p.setBedrooms((Integer) bedroomsSpinner.getValue());
        p.setBathrooms((Integer) bathroomsSpinner.getValue());
        p.setStatus((String) statusCombo.getSelectedItem());
        if (!imagePathField.getText().isBlank()) p.setImagePath(imagePathField.getText().trim());
        if (p.getListedDate() == null) p.setListedDate(LocalDate.now());

        // FEEDBACK: Disable buttons and show loading cursor
        saveBtn.setEnabled(false);
        cancelBtn.setEnabled(false);
        saveBtn.setText("Saving…");
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        new Thread(() -> {
            rw.ac.auca.realestate.client.Result<Void> res = 
                (property == null) ? controller.add(p) : controller.update(p);
            
            SwingUtilities.invokeLater(() -> {
                setCursor(Cursor.getDefaultCursor());
                if (res.isSuccess()) {
                    saved = true;
                    dispose();
                } else {
                    saveBtn.setEnabled(true);
                    cancelBtn.setEnabled(true);
                    saveBtn.setText(property == null ? "Create Property" : "Save Changes");
                    JOptionPane.showMessageDialog(this, res.getError(), "Save Failed", JOptionPane.ERROR_MESSAGE);
                }
            });
        }).start();
    }

    private void populateFields() {
        addressField.setText(property.getAddress());
        cityField.setText(property.getCity());
        districtField.setText(property.getDistrict() != null ? property.getDistrict() : "");
        typeCombo.setSelectedItem(property.getPropertyType());
        areaField.setText(String.valueOf(property.getAreaM2()));
        if (property.getBedrooms() != null) bedroomsSpinner.setValue(property.getBedrooms());
        if (property.getBathrooms() != null) bathroomsSpinner.setValue(property.getBathrooms());
        statusCombo.setSelectedItem(property.getStatus());
        if (property.getImagePath() != null) imagePathField.setText(property.getImagePath());
    }
    private void addFormRow(JPanel form, String label, JComponent field, JLabel errLbl) {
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
