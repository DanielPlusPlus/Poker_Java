package graphics;

import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertTrue;

class LeaderboardAreaTest {
    @Test
    void distributesRowsAcrossAvailableHeightIncludingTopAndBottom() {
        LeaderboardArea area = new LeaderboardArea();
        area.setText("First\nSecond\nThird");
        area.setFont(new Font(Font.DIALOG, Font.BOLD, 18));
        area.setForeground(Color.WHITE);
        area.setBackground(Color.BLACK);
        area.setSize(300, 200);

        BufferedImage image = new BufferedImage(300, 200, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        try {
            area.paint(graphics);
        } finally {
            graphics.dispose();
        }

        assertTrue(hasBrightPixelBetween(image, 10, 55),
                "The first leaderboard row should use the upper part of the area.");
        assertTrue(hasBrightPixelBetween(image, 145, 190),
                "The last leaderboard row should use the lower part of the area.");
    }

    private boolean hasBrightPixelBetween(BufferedImage image, int minY, int maxY) {
        for(int y = minY; y <= maxY; ++y) {
            for(int x = 0; x < image.getWidth(); ++x) {
                if((image.getRGB(x, y) & 0x00FFFFFF) == 0x00FFFFFF) {
                    return true;
                }
            }
        }
        return false;
    }
}