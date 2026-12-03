package main;
import graphics.PokerFrame;

import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.IOException;

public class TemporarySecondPlayer {
    public static void main(String[] args) throws IOException, LineUnavailableException,
                                                  UnsupportedAudioFileException,
                                                  InterruptedException {
        configureClientMode();
        new PokerFrame(2);
    }

    static void configureClientMode() {
        System.setProperty("poker.server.start", "false");
    }
}