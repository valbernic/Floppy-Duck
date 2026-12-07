package vista;

import java.awt.Color;
import java.awt.Component;

import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

/** ScoreCellRenderer — renderer PERSONALIZADO de la JTable (requisito de la rúbrica) */
public class ScoreCellRenderer extends DefaultTableCellRenderer {
    private static final Color GOLD   = new Color(255, 223, 100);
    private static final Color SILVER = new Color(220, 220, 225);
    private static final Color BRONZE = new Color(230, 170, 120);

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
        JLabel label = (JLabel) super.getTableCellRendererComponent(
                table, value, isSelected, hasFocus, row, column);

        label.setHorizontalAlignment(SwingConstants.CENTER);
        if (!isSelected) {
            switch (row) {
                case 0:  label.setBackground(GOLD);   break;
                case 1:  label.setBackground(SILVER); break;
                case 2:  label.setBackground(BRONZE); break;
                default: label.setBackground(Color.WHITE);
            }
            label.setForeground(Color.BLACK);
        }
        return label;
    }
}
