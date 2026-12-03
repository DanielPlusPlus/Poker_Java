package graphics;

import javax.swing.ImageIcon;
import java.awt.Image;

final class AppIcon {
    private AppIcon() {}

    static Image getImage() {
        return getImage(AssetPaths.APP_ICON);
    }

    static Image getImage(String imagePath) {
        return new ImageIcon(imagePath).getImage();
    }
}