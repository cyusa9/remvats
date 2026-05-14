package rw.ac.auca.realestate.view;

import rw.ac.auca.realestate.client.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

/**
 * Alternating row background renderer — even rows white, odd rows light blue-grey.
 */
public class AlternatingRowRenderer extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column) {

        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        setFont(UITheme.FONT_TABLE);
        setForeground(UITheme.TEXT_PRIMARY);

        if (!isSelected) {
            setBackground(row % 2 == 0 ? UITheme.BG_CARD : UITheme.TABLE_ALT_ROW);
        }
        setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        return this;
    }
}
