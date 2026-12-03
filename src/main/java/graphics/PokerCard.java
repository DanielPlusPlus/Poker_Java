package graphics;
import java.awt.Image;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.*;

public class PokerCard extends JLabel {
    private ImageIcon originalIcon;

    public PokerCard(String str, int x, int y) {
        super();
        this.setFocusable(false);
        this.setBorder(null);
        this.setBounds(x, y, 65, 90);
        setIcon(new ImageIcon(str));
    }

    @Override
    public void setIcon(Icon icon) {
        if(icon instanceof ImageIcon) {
            originalIcon = (ImageIcon) icon;
            updateScaledIcon();
        }
        else {
            super.setIcon(icon);
        }
    }

    @Override
    public void setBounds(int x, int y, int width, int height) {
        super.setBounds(x, y, width, height);
        updateScaledIcon();
    }

    private void updateScaledIcon() {
        if(originalIcon == null || getWidth() <= 0 || getHeight() <= 0) {
            return;
        }

        Image scaled = originalIcon.getImage().getScaledInstance(
                getWidth(),
                getHeight(),
                Image.SCALE_SMOOTH
        );
        super.setIcon(new ImageIcon(scaled));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D qualityGraphics = (Graphics2D) graphics.create();
        try {
            GraphicsQuality.enable(qualityGraphics);
            super.paintComponent(qualityGraphics);
        } finally {
            qualityGraphics.dispose();
        }
    }
}