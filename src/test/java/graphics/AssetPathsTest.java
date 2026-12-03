package graphics;

import console.Card;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

class AssetPathsTest {
    @Test
    void configuredImagesAndSoundsExist() {
        String[] assetPaths = {
                AssetPaths.MENU_BACKGROUND,
                AssetPaths.GAME_BACKGROUND,
                AssetPaths.APP_ICON,
                AssetPaths.LEFT_ARROW,
                AssetPaths.MUSIC_ON,
                AssetPaths.MUSIC_OFF,
                AssetPaths.TITLE,
                AssetPaths.WIN_TEXT,
                AssetPaths.CARD_BACK,
                AssetPaths.FIREWORKS,
                AssetPaths.MENU_MUSIC,
                AssetPaths.FIREWORKS_SOUND
        };

        for(String assetPath : assetPaths) {
            assertTrue(Files.isRegularFile(Path.of(assetPath)),
                    "Expected asset to exist: " + assetPath);
        }
    }

    @Test
    void cardPathsMatchAllCardFiles() {
        String[] ranks = {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};
        String[] suits = {"h", "d", "c", "s"};

        for(String rank : ranks) {
            for(String suit : suits) {
                String cardPath = AssetPaths.card(new Card(suit, rank));
                assertTrue(Files.isRegularFile(Path.of(cardPath)),
                        "Expected card image to exist: " + cardPath);
            }
        }
    }
}