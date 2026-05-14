package rw.ac.auca.realestate.client;

import com.formdev.flatlaf.FlatLightLaf;
import rw.ac.auca.realestate.view.GuestFrame;

import javax.swing.*;
import java.awt.*;

public class ClientMain {
    public static void main(String[] args) {
        // ── Apply FlatLaf modern look and feel ────────────────────────────
        try {
            FlatLightLaf.setup();
            // Fine-tune global FlatLaf properties
            UIManager.put("Button.arc",              8);
            UIManager.put("Component.arc",           6);
            UIManager.put("TextComponent.arc",       6);
            UIManager.put("ScrollBar.thumbArc",      999);
            UIManager.put("ScrollBar.width",         8);
            UIManager.put("Table.rowHeight",         32);
            UIManager.put("defaultFont",             UITheme.FONT_BODY);
            UIManager.put("Button.font",             UITheme.FONT_BOLD);
            UIManager.put("TableHeader.font",        UITheme.FONT_TABLE_H);
            UIManager.put("TabbedPane.font",         UITheme.FONT_BOLD);
            UIManager.put("Label.font",              UITheme.FONT_BODY);
            UIManager.put("TextField.font",          UITheme.FONT_BODY);
            UIManager.put("ComboBox.font",           UITheme.FONT_BODY);
            UIManager.put("PasswordField.font",      UITheme.FONT_BODY);
            UIManager.put("TextArea.font",           UITheme.FONT_BODY);
            UIManager.put("Spinner.font",            UITheme.FONT_BODY);
        } catch (Exception e) {
            System.err.println("[UI] FlatLaf not available, using system L&F: " + e.getMessage());
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
        }

        // Enable anti-aliased text rendering
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        // Launch guest view on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            GuestFrame guest = new GuestFrame();
            guest.setVisible(true);
        });
    }
}
