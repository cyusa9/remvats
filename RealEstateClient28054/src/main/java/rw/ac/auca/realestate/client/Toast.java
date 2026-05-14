package rw.ac.auca.realestate.client;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Toast-style notification — appears bottom-right, auto-dismisses after 3 seconds.
 * Usage: Toast.show(parentFrame, "Property saved.", Toast.Type.SUCCESS);
 */
public class Toast extends JWindow {

    public enum Type { SUCCESS, ERROR, INFO, WARNING }

    private Toast(Window parent, String message, Type type) {
        super(parent);

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 10)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBackground(bgColor(type));

        JLabel icon = new JLabel(icon(type));
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));

        JLabel text = new JLabel(message);
        text.setFont(UITheme.FONT_BODY);
        text.setForeground(Color.WHITE);

        panel.add(icon);
        panel.add(text);
        setContentPane(panel);
        pack();

        // Position bottom-right of parent
        if (parent != null) {
            Rectangle pb = parent.getBounds();
            setLocation(pb.x + pb.width - getWidth() - 24,
                        pb.y + pb.height - getHeight() - 48);
        }

        setBackground(new Color(0, 0, 0, 0));
    }

    private static Color bgColor(Type t) {
        return switch (t) {
            case SUCCESS -> UITheme.SUCCESS;
            case ERROR   -> UITheme.DANGER;
            case WARNING -> UITheme.WARNING;
            default      -> UITheme.PRIMARY;
        };
    }

    private static String icon(Type t) {
        return switch (t) {
            case SUCCESS -> "✓";
            case ERROR   -> "✕";
            case WARNING -> "⚠";
            default      -> "ℹ";
        };
    }

    /** Show a toast on the given parent window. Auto-dismisses after 3 s. */
    public static void show(Window parent, String message, Type type) {
        SwingUtilities.invokeLater(() -> {
            Toast toast = new Toast(parent, message, type);
            toast.setVisible(true);
            Timer timer = new Timer(3000, e -> toast.dispose());
            timer.setRepeats(false);
            timer.start();
        });
    }
}
