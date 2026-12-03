package graphics;

import javax.swing.JTextArea;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

final class LeaderboardArea extends JTextArea {
    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            g2.setColor(getBackground());
            g2.fillRect(0, 0, getWidth(), getHeight());

            List<String> rows = new ArrayList<>();
            for(String row : getText().split("\\R")) {
                if(!row.isBlank()) {
                    rows.add(row);
                }
            }
            if(rows.isEmpty()) {
                return;
            }

            Insets insets = getInsets();
            Insets margin = getMargin();
            FontMetrics metrics = g2.getFontMetrics(getFont());
            int contentTop = insets.top + margin.top;
            int contentHeight = getHeight() - contentTop - insets.bottom - margin.bottom;
            double rowHeight = (double) contentHeight / rows.size();

            g2.setFont(getFont());
            g2.setColor(Color.WHITE);
            g2.setRenderingHint(
                    RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON
            );
            int x = insets.left + margin.left;
            for(int i = 0; i < rows.size(); ++i) {
                int baseline = (int) Math.round(
                        contentTop + i * rowHeight + (rowHeight - metrics.getHeight()) / 2
                                + metrics.getAscent()
                );
                g2.drawString(rows.get(i), x, baseline);
            }
        } finally {
            g2.dispose();
        }
    }
}