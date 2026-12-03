package graphics;

import org.junit.jupiter.api.Test;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GraphicsQualityTest {
    @Test
    void enablesHighQualityHintsOnGraphics2D() {
        BufferedImage image = new BufferedImage(4, 4, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            GraphicsQuality.enable(graphics);

            assertEquals(RenderingHints.VALUE_ANTIALIAS_ON,
                    graphics.getRenderingHint(RenderingHints.KEY_ANTIALIASING));
            assertEquals(RenderingHints.VALUE_TEXT_ANTIALIAS_ON,
                    graphics.getRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING));
            assertEquals(RenderingHints.VALUE_INTERPOLATION_BICUBIC,
                    graphics.getRenderingHint(RenderingHints.KEY_INTERPOLATION));
            assertEquals(RenderingHints.VALUE_RENDER_QUALITY,
                    graphics.getRenderingHint(RenderingHints.KEY_RENDERING));
        } finally {
            graphics.dispose();
        }
    }

    @Test
    void acceptsNonTwoDimensionalGraphics() {
        Graphics graphics = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB).getGraphics();
        try {
            GraphicsQuality.enable(graphics);
        } finally {
            graphics.dispose();
        }
    }
}