package rw.ac.auca.realestate.controller;

import rw.ac.auca.realestate.client.CurrentSession;
import rw.ac.auca.realestate.client.RMIClientFactory;
import rw.ac.auca.realestate.entity.User;

import javax.swing.*;
import java.util.Collections;
import java.util.List;

public class UserController {

    /** Passes the current session role to every mutating RMI call for server-side RBAC. */
    private String callerRole() { return CurrentSession.getInstance().getRole(); }

    // ── Authentication ───────────────────────────────────────────────────────

    public boolean login(String username, String password) {
        try {
            return RMIClientFactory.getUserService().login(username, password);
        } catch (Exception e) {
            showError("Login error: " + e.getMessage() + "\nIs the server running on port 4500?");
            return false;
        }
    }

    public String generateOTP(String username) {
        try {
            return RMIClientFactory.getUserService().generateOTP(username);
        } catch (Exception e) {
            showError("Could not generate OTP: " + e.getMessage());
            return null;
        }
    }

    public boolean verifyOTP(String username, String otp) {
        try {
            return RMIClientFactory.getUserService().verifyOTP(username, otp);
        } catch (Exception e) {
            showError("Verification error: " + e.getMessage());
            return false;
        }
    }

    public User getUserByUsername(String username) {
        try {
            return RMIClientFactory.getUserService().getUserByUsername(username);
        } catch (Exception e) {
            showError("Could not load user session: " + e.getMessage());
            return null;
        }
    }

    // ── CRUD (ADMIN only — RBAC enforced server-side) ────────────────────────

    public List<User> loadAll() {
        try {
            return RMIClientFactory.getUserService().getAllUsers(callerRole());
        } catch (Exception e) {
            showError("Could not load users: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public boolean add(User user) {
        try {
            boolean ok = RMIClientFactory.getUserService().addUser(user, callerRole());
            if (ok) showInfo("User created successfully.");
            else    showError("Save failed. Check validation rules or permissions.");
            return ok;
        } catch (Exception e) {
            showError("Server error: " + e.getMessage());
            return false;
        }
    }

    public boolean resetPassword(long userId, String newPassword) {
        try {
            boolean ok = RMIClientFactory.getUserService().resetPassword(userId, newPassword, callerRole());
            if (ok) showInfo("Password reset successfully.");
            else    showError("Reset failed.");
            return ok;
        } catch (Exception e) {
            showError("Server error: " + e.getMessage());
            return false;
        }
    }

    public boolean deactivate(long userId) {
        try {
            boolean ok = RMIClientFactory.getUserService().deactivateUser(userId, callerRole());
            if (ok) showInfo("User deactivated.");
            else    showError("Deactivation failed.");
            return ok;
        } catch (Exception e) {
            showError("Server error: " + e.getMessage());
            return false;
        }
    }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(null, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(null, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
