package rw.ac.auca.realestate.view;

import rw.ac.auca.realestate.client.CurrentSession;
import rw.ac.auca.realestate.client.Toast;
import rw.ac.auca.realestate.client.UITheme;
import rw.ac.auca.realestate.controller.UserController;
import rw.ac.auca.realestate.entity.User;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final UserController userController = new UserController();
    private final GuestFrame guestFrame;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JLabel statusLabel;

    public LoginFrame() { this(null); }

    public LoginFrame(GuestFrame guestFrame) {
        this.guestFrame = guestFrame;
        setTitle("REMVATS — Login");
        setSize(460, guestFrame != null ? 560 : 580);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_PAGE);

        // ── Left accent strip ────────────────────────────────────────────
        JPanel accent = new JPanel();
        accent.setBackground(UITheme.PRIMARY);
        accent.setPreferredSize(new Dimension(8, 0));
        root.add(accent, BorderLayout.WEST);

        // ── Main card ────────────────────────────────────────────────────
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(UITheme.BG_CARD);
        card.setBorder(BorderFactory.createEmptyBorder(40, 48, 32, 48));

        // Logo / brand
        JLabel logo = new JLabel("🏘  Rwanda Realty Hub");
        logo.setFont(new Font("Inter", Font.BOLD, 20));
        logo.setForeground(UITheme.PRIMARY);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Real Estate Valuation & Trends System");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(UITheme.TEXT_SECONDARY);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setForeground(UITheme.BORDER);

        JLabel heading = new JLabel("Sign in to your account");
        heading.setFont(UITheme.FONT_HEADING);
        heading.setForeground(UITheme.TEXT_PRIMARY);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Username field
        JLabel userLbl = new JLabel("Username");
        userLbl.setFont(UITheme.FONT_BOLD);
        userLbl.setForeground(UITheme.TEXT_PRIMARY);
        userLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        usernameField = new JTextField();
        usernameField.setFont(UITheme.FONT_BODY);
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Password field
        JLabel pwdLbl = new JLabel("Password");
        pwdLbl.setFont(UITheme.FONT_BOLD);
        pwdLbl.setForeground(UITheme.TEXT_PRIMARY);
        pwdLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        passwordField = new JPasswordField();
        passwordField.setFont(UITheme.FONT_BODY);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Status label (inline error)
        statusLabel = new JLabel(" ");
        statusLabel.setFont(UITheme.FONT_SMALL);
        statusLabel.setForeground(UITheme.DANGER);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Login button
        loginButton = UITheme.primaryButton("Sign In");
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.addActionListener(e -> performLogin());

        getRootPane().setDefaultButton(loginButton);

        // Assemble card
        card.add(logo);
        card.add(Box.createVerticalStrut(4));
        card.add(sub);
        card.add(Box.createVerticalStrut(24));
        card.add(sep);
        card.add(Box.createVerticalStrut(24));
        card.add(heading);
        card.add(Box.createVerticalStrut(20));
        card.add(userLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(usernameField);
        card.add(Box.createVerticalStrut(14));
        card.add(pwdLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(6));
        card.add(statusLabel);
        card.add(Box.createVerticalStrut(20));
        card.add(loginButton);

        if (guestFrame != null) {
            card.add(Box.createVerticalStrut(12));
            JButton backBtn = new JButton("← Browse as Guest");
            backBtn.setFont(UITheme.FONT_SMALL);
            backBtn.setForeground(UITheme.PRIMARY);
            backBtn.setBorderPainted(false);
            backBtn.setContentAreaFilled(false);
            backBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            backBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
            backBtn.addActionListener(e -> { this.dispose(); guestFrame.setVisible(true); });
            card.add(backBtn);
        } else {
            // Standalone login (e.g. after logout) — offer guest browsing
            card.add(Box.createVerticalStrut(12));
            JSeparator divider = new JSeparator();
            divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
            divider.setForeground(UITheme.BORDER);
            divider.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(divider);
            card.add(Box.createVerticalStrut(10));
            JButton guestBtn = new JButton("👁  Continue as Guest — Browse Properties");
            guestBtn.setFont(UITheme.FONT_SMALL);
            guestBtn.setForeground(UITheme.TEXT_SECONDARY);
            guestBtn.setBorderPainted(false);
            guestBtn.setContentAreaFilled(false);
            guestBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            guestBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
            guestBtn.addActionListener(e -> {
                this.dispose();
                SwingUtilities.invokeLater(() -> new GuestFrame().setVisible(true));
            });
            card.add(guestBtn);
        }

        card.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("Rwanda Realty Hub  ·  REMVATS  ·  Real Estate Valuation & Trends");
        footer.setFont(UITheme.FONT_SMALL);
        footer.setForeground(UITheme.TEXT_SECONDARY);
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(footer);

        root.add(card, BorderLayout.CENTER);
        setContentPane(root);
    }

    // ─────────────────────────────────────────────────────────────────────

    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Username and password are required.");
            usernameField.setBorder(username.isEmpty()
                ? UITheme.fieldBorderInvalid() : UITheme.fieldBorder());
            passwordField.setBorder(password.isEmpty()
                ? UITheme.fieldBorderInvalid() : UITheme.fieldBorder());
            return;
        }

        statusLabel.setText(" ");
        usernameField.setBorder(UITheme.fieldBorder());
        passwordField.setBorder(UITheme.fieldBorder());

        loginButton.setEnabled(false);
        loginButton.setText("Signing in…");
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        new Thread(() -> {
            boolean valid = userController.login(username, password);
            SwingUtilities.invokeLater(() -> {
                loginButton.setEnabled(true);
                loginButton.setText("Sign In");
                setCursor(Cursor.getDefaultCursor());
                if (valid) {
                    requestOTP(username);
                } else {
                    statusLabel.setText("Invalid username or password.");
                    passwordField.setText("");
                    passwordField.setBorder(UITheme.fieldBorderInvalid());
                }
            });
        }).start();
    }

    private void requestOTP(String username) {
        String otp = userController.generateOTP(username);
        if (otp != null) showOTPDialog(username, otp);
    }

    private void showOTPDialog(String username, String generatedOtp) {
        JDialog dlg = new JDialog(this, "OTP Verification", true);
        dlg.setSize(400, 300);
        dlg.setLocationRelativeTo(this);
        dlg.setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(UITheme.BG_CARD);
        panel.setBorder(BorderFactory.createEmptyBorder(32, 40, 32, 40));

        JLabel title = new JLabel("Two-Factor Verification");
        title.setFont(UITheme.FONT_HEADING);
        title.setForeground(UITheme.TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel otpDisplay = new JLabel("Your OTP: " + generatedOtp);
        otpDisplay.setFont(new Font("Inter", Font.BOLD, 22));
        otpDisplay.setForeground(UITheme.PRIMARY);
        otpDisplay.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel hint = new JLabel("Valid for 5 minutes. Enter the code below.");
        hint.setFont(UITheme.FONT_SMALL);
        hint.setForeground(UITheme.TEXT_SECONDARY);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel otpLbl = new JLabel("Enter OTP");
        otpLbl.setFont(UITheme.FONT_BOLD);
        otpLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField otpField = new JTextField();
        otpField.setFont(new Font("Inter", Font.BOLD, 18));
        otpField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        otpField.setAlignmentX(Component.LEFT_ALIGNMENT);
        otpField.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel errLbl = new JLabel(" ");
        errLbl.setFont(UITheme.FONT_SMALL);
        errLbl.setForeground(UITheme.DANGER);
        errLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton verifyBtn = UITheme.primaryButton("Verify & Continue");
        verifyBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        verifyBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

        verifyBtn.addActionListener(e -> {
            String entered = otpField.getText().trim();
            verifyBtn.setEnabled(false);
            verifyBtn.setText("Verifying…");
            new Thread(() -> {
                boolean ok = userController.verifyOTP(username, entered);
                SwingUtilities.invokeLater(() -> {
                    verifyBtn.setEnabled(true);
                    verifyBtn.setText("Verify & Continue");
                    if (ok) {
                        dlg.dispose();
                        openMainFrame(username);
                    } else {
                        errLbl.setText("Invalid or expired OTP. Try again.");
                        otpField.setBorder(UITheme.fieldBorderInvalid());
                    }
                });
            }).start();
        });

        dlg.getRootPane().setDefaultButton(verifyBtn);

        panel.add(title);
        panel.add(Box.createVerticalStrut(16));
        panel.add(otpDisplay);
        panel.add(Box.createVerticalStrut(4));
        panel.add(hint);
        panel.add(Box.createVerticalStrut(20));
        panel.add(otpLbl);
        panel.add(Box.createVerticalStrut(6));
        panel.add(otpField);
        panel.add(Box.createVerticalStrut(4));
        panel.add(errLbl);
        panel.add(Box.createVerticalStrut(16));
        panel.add(verifyBtn);

        dlg.setContentPane(panel);
        dlg.setVisible(true);
    }

    private void openMainFrame(String username) {
        User userObj = userController.getUserByUsername(username);
        String role = userObj != null ? userObj.getRole() : "AGENT";
        CurrentSession.getInstance().login(userObj);
        this.dispose();
        if (guestFrame != null) guestFrame.dispose();
        SwingUtilities.invokeLater(() -> {
            MainFrame mf = new MainFrame(username, role);
            mf.setVisible(true);
            Toast.show(mf, "Welcome back, " + username + "!", Toast.Type.SUCCESS);
        });
    }
}
