package rw.ac.auca.realestate.view;

import rw.ac.auca.realestate.client.UITheme;
import rw.ac.auca.realestate.controller.UserController;
import rw.ac.auca.realestate.entity.User;

import javax.swing.*;
import java.awt.*;

public class UserFormDialog extends JDialog {

    private final UserController controller = new UserController();
    private boolean saved = false;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleCombo;
    private JLabel usernameErr, passwordErr;

    public UserFormDialog(JFrame parent) {
        super(parent, "New User", true);
        setSize(460, 380);
        setLocationRelativeTo(parent);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_PAGE);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setPreferredSize(new Dimension(0, 52));
        header.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        JLabel title = new JLabel("Create New User");
        title.setFont(UITheme.FONT_HEADING);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        root.add(header, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(UITheme.BG_CARD);
        form.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        usernameField = new JTextField();
        usernameField.setFont(UITheme.FONT_BODY);
        usernameField.setBorder(UITheme.fieldBorder());

        passwordField = new JPasswordField();
        passwordField.setFont(UITheme.FONT_BODY);
        passwordField.setBorder(UITheme.fieldBorder());

        roleCombo = new JComboBox<>(new String[]{"AGENT", "ADMIN"});
        roleCombo.setFont(UITheme.FONT_BODY);

        usernameErr = errLabel();
        passwordErr = errLabel();

        // Password hint
        JLabel pwdHint = new JLabel("Min 8 characters, at least one digit.");
        pwdHint.setFont(UITheme.FONT_SMALL);
        pwdHint.setForeground(UITheme.TEXT_SECONDARY);
        pwdHint.setAlignmentX(Component.LEFT_ALIGNMENT);

        addRow(form, "Username *",  usernameField, usernameErr);
        addRow(form, "Password *",  passwordField, passwordErr);
        form.add(pwdHint);
        form.add(Box.createVerticalStrut(10));
        addRow(form, "Role",        roleCombo,     null);

        root.add(form, BorderLayout.CENTER);

        // Buttons
        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        btnBar.setBackground(UITheme.BG_PAGE);
        btnBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));
        JButton cancelBtn = UITheme.secondaryButton("Cancel");
        JButton saveBtn   = UITheme.primaryButton("Create User");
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

    private void save() {
        boolean valid = true;
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty()) {
            usernameField.setBorder(UITheme.fieldBorderInvalid());
            usernameErr.setText("Username is required.");
            valid = false;
        } else { usernameField.setBorder(UITheme.fieldBorderValid()); usernameErr.setText(" "); }

        if (password.length() < 8 || password.chars().noneMatch(Character::isDigit)) {
            passwordField.setBorder(UITheme.fieldBorderInvalid());
            passwordErr.setText("Min 8 chars, at least one digit.");
            valid = false;
        } else { passwordField.setBorder(UITheme.fieldBorderValid()); passwordErr.setText(" "); }

        if (!valid) return;

        User u = new User(username, password, (String) roleCombo.getSelectedItem());
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new Thread(() -> {
            boolean ok = controller.add(u);
            SwingUtilities.invokeLater(() -> {
                setCursor(Cursor.getDefaultCursor());
                if (ok) { saved = true; dispose(); }
            });
        }).start();
    }

    public boolean isSaved() { return saved; }

    private JLabel errLabel() {
        JLabel l = new JLabel(" ");
        l.setFont(UITheme.FONT_SMALL);
        l.setForeground(UITheme.DANGER);
        return l;
    }
}
