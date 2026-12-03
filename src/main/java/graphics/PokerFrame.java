package graphics;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public class PokerFrame extends JFrame {
    static Dimension dim = new Dimension(Toolkit.getDefaultToolkit().getScreenSize());
    public static final int SCREEN_WIDTH = (int)dim.getWidth();
    public static final int SCREEN_HEIGHT = (int)dim.getHeight();

    public PokerFrame(int id) throws UnsupportedAudioFileException, IOException,
                                     LineUnavailableException, InterruptedException {
        this.setIconImage(AppIcon.getImage());
        PokerPanel pokerPanel = new PokerPanel(id, SCREEN_WIDTH, SCREEN_HEIGHT);
        this.setContentPane(pokerPanel);
        this.pack();
        this.setLocationRelativeTo(null);
        this.setMinimumSize(new Dimension(640, 360));
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setTitle("Poker");
        this.setResizable(true);
        this.setVisible(true);
    }
}