package rw.ac.auca.realestate.view;

import rw.ac.auca.realestate.client.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

/**
 * Renders the Status column with colour-coded badges.
 * AVAILABLE → green   SOLD → red   RENTED → orange   DELETED → grey
 */
public class StatusCellRenderer extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column) {

        JLabel lbl = (JLabel) super.getTableCellRendererComponent(
            table, value, isSelected, hasFocus, row, column);

        String status = value != null ? value.toString() : "";
        lbl.setText(" " + status + " ");
        lbl.setHorizontalAlignment(SwingConstants.CENTER);
        lbl.setFont(UITheme.FONT_SMALL);
        lbl.setForeground(Color.WHITE);
        lbl.setOpaque(true);

        if (!isSelected) {
            lbl.setBackground(UITheme.statusColor(status));
        }
        return lbl;
    }
}
