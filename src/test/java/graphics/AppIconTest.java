package graphics;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppIconTest {
    @Test
    void loadsDefaultApplicationIcon() {
        java.awt.Image image = AppIcon.getImage();

        assertTrue(image.getWidth(null) > 0);
        assertTrue(image.getHeight(null) > 0);
    }

    @Test
    void loadsImageFromConfiguredPath() throws Exception {
        Path imagePath = Files.createTempFile("pokerAppIcon", ".png");
        try {
            BufferedImage expectedImage = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
            expectedImage.setRGB(0, 0, Color.RED.getRGB());
            assertTrue(ImageIO.write(expectedImage, "png", imagePath.toFile()));

            java.awt.Image image = AppIcon.getImage(imagePath.toString());

            assertEquals(16, image.getWidth(null));
            assertEquals(16, image.getHeight(null));
        } finally {
            Files.deleteIfExists(imagePath);
        }
    }
}