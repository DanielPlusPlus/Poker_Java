package graphics;

import console.Card;

import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

final class AssetPaths {
    private static final Path ASSET_ROOT = findAssetRoot();
    static final String MENU_BACKGROUND = asset("images/backgrounds/menu_background.jpg");
    static final String GAME_BACKGROUND = asset("images/backgrounds/game_background.jpg");
    static final String APP_ICON = asset("images/icons/icon.png");
    static final String LEFT_ARROW = asset("images/icons/left_arrow.png");
    static final String MUSIC_ON = asset("images/icons/music_on.png");
    static final String MUSIC_OFF = asset("images/icons/music_off.png");
    static final String TITLE = asset("images/texts/title.png");
    static final String WIN_TEXT = asset("images/texts/winText2.png");
    static final String CARD_BACK = asset("images/cards/cards_back.png");
    static final String FIREWORKS = asset("images/effects/fireworks.gif");
    static final String MENU_MUSIC = asset("music/menu_music.wav");
    static final String FIREWORKS_SOUND = asset("music/fireworks.wav");

    private AssetPaths() {}

    static String card(Card card) {
        return asset("images/cards/"
                + card.rank.toLowerCase(Locale.ROOT)
                + "_"
                + card.suit.toLowerCase(Locale.ROOT)
                + ".png");
    }

    private static String asset(String relativePath) {
        return ASSET_ROOT.resolve(relativePath).toString();
    }

    private static Path findAssetRoot() {
        Path codeLocation = codeLocation();
        Path root = findAssetRoot(codeLocation);
        if(root != null) {
            return root;
        }

        root = findAssetRoot(Path.of("").toAbsolutePath());
        return root == null ? Path.of("").toAbsolutePath() : root;
    }

    private static Path codeLocation() {
        try {
            return Path.of(AssetPaths.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI()).toAbsolutePath();
        } catch(URISyntaxException exception) {
            throw new IllegalStateException("Could not locate application assets.", exception);
        }
    }

    private static Path findAssetRoot(Path startingPath) {
        Path current = Files.isRegularFile(startingPath) ? startingPath.getParent() : startingPath;
        while(current != null) {
            if(Files.isDirectory(current.resolve("assets"))) {
                return current.resolve("assets");
            }
            current = current.getParent();
        }
        return null;
    }
}