package graphics;

import console.Player;
import console.Dealer;
import console.PokerRound;
import server_client.GameSocket;
import sql.LeaderboardService;
import sql.UsernameService;
import sql.ChipsService;

import javax.sound.sampled.*;
import javax.swing.*;

import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PokerPanel extends JPanel implements ActionListener, MouseListener {
    private static final Logger LOGGER = Logger.getLogger(PokerPanel.class.getName());
    static final int BASE_WIDTH = 1920;
    static final int BASE_HEIGHT = 1080;
    public final int screenWidth;
    public final int screenHeight;
    private double scaleFactor = 1.0;
    int id;

    LeaderboardArea rankingArea;

    Image BG;
    Image titleImage;
    Image table;

    AudioInputStream audioStream;
    File file;
    Clip clip;

    ImageIcon musicOn, musicOff;
    Image backArrow;

    JLabel nameLabel;
    JLabel musicLabel, backLabel;

    PokerButton menuB1, menuB2, menuB3, menuB4;

    static int STATE = 0;

    Player player1, player2;
    PokerCard c1, c2, c3, c4, c5;

    Dealer dealer;

    final PokerRound round;

    int initialCardCount, initialCardCount2, hv;

    Random random;

    public long bet;

    String[] bettingOptions, yesNoOptions;

    int discarded;

    boolean newGame;

    boolean enabled, enabled2;
    boolean running, isRunning, refreshed;
    boolean changeableWhite, changeableGreen, changeableRed;
    boolean playerWon, next;
    private boolean roundEnding;
    private boolean roundWon;
    private Timer roundEndTimer;

    String playerNumber;

    final GameSocket gameSocket = new GameSocket();

    private final MultiplayerController multiplayerController =
            new MultiplayerController(this);

    private final SinglePlayerController singlePlayerController =
            new SinglePlayerController(this);

    Image winGif;
    Image winText;

    File file2;
    Clip clip2;
    AudioInputStream audioStream2;

    public PokerPanel(int id) throws UnsupportedAudioFileException,
                                    IOException,
                                    LineUnavailableException,
                                    InterruptedException {
        this(id, BASE_WIDTH, BASE_HEIGHT);
    }

    private void layoutLeaderboard() {
        int width = getWidth();
        int height = getHeight();

        if(width <= 0 || height <= 0) {
            return;
        }

        int margin = Math.max(scale(30), width / 12);
        int top = Math.max(scale(150), height / 5);
        int bottom = Math.max(scale(30), height / 12);

        rankingArea.setBounds(
                margin,
                top,
                Math.max(1, width - 2 * margin),
                Math.max(1, height - top - bottom)
        );

        int fontSize = Math.max(14, scale(70));
        int availableWidth = rankingArea.getWidth() - scale(20);
        Font font;

        do {
            font = new Font("Algerian", Font.BOLD, fontSize);
            if(rankingArea.getFontMetrics(font).getHeight() <= rankingArea.getHeight()
                    && rankingArea.getFontMetrics(font).stringWidth("Player 0000: 0000000000") <= availableWidth) {
                break;
            }
            --fontSize;
        } while(fontSize > 14);

        rankingArea.setFont(font);
        backLabel.setBounds(
                Math.max(0, margin / 2 - scale(25)),
                Math.max(0, margin / 2 - scale(25)),
                scale(70),
                scale(70)
        );
    }

    public PokerPanel(int id, int screenWidth, int screenHeight) throws UnsupportedAudioFileException,
                                                                        IOException,
                                                                        LineUnavailableException,
                                                                        InterruptedException {
        this.id = id;
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;

        updateScaleFactor(screenWidth, screenHeight);

        setPreferredSize(new Dimension(
                screenWidth / 2,
                screenHeight / 2
        ));

        setBackground(Color.BLACK);
        setFocusable(false);
        setLayout(null);

        random = new Random();

        hv = 0;
        discarded = 0;

        bettingOptions = new String[]{"fold", "raise", "call"};
        yesNoOptions = new String[]{"Yes", "No"};

        new UsernameService(id);
        new ChipsService(id);

        player1 = new Player(
                UsernameService.name,
                ChipsService.chips
        );

        layoutLeaderboard();

        player2 = new Player("AI", player1.chips);

        dealer = new Dealer();

        round = new PokerRound(
                player1,
                player2,
                dealer
        );

        rankingArea = new LeaderboardArea();

        musicLabel = new JLabel();
        backLabel = new JLabel();

        nameLabel = new JLabel(UsernameService.name);

        menuB1 = new PokerButton("SINGLEPLAYER", Color.WHITE);
        menuB2 = new PokerButton("LEADERBOARD", Color.WHITE);
        menuB3 = new PokerButton("MULTIPLAYER", Color.WHITE);
        menuB4 = new PokerButton("EXIT", Color.WHITE);

        configureHoverEffect(menuB1);
        configureHoverEffect(menuB2);
        configureHoverEffect(menuB3);
        configureHoverEffect(menuB4);

        file = new File(AssetPaths.MENU_MUSIC);
        file2 = new File(AssetPaths.FIREWORKS_SOUND);

        audioStream2 = AudioSystem.getAudioInputStream(file2);
        audioStream = AudioSystem.getAudioInputStream(file);

        clip2 = AudioSystem.getClip();
        clip2.open(audioStream2);

        clip = AudioSystem.getClip();
        clip.open(audioStream);

        clip.start();

        winText = new ImageIcon(AssetPaths.WIN_TEXT).getImage();

        winGif = Toolkit.getDefaultToolkit().getImage(
                AssetPaths.FIREWORKS
        );

        MediaTracker mt = new MediaTracker(this);

        mt.addImage(winGif, 0);
        mt.waitForAll();

        BG = new ImageIcon(AssetPaths.MENU_BACKGROUND).getImage();

        table = new ImageIcon(AssetPaths.GAME_BACKGROUND).getImage();

        musicOn = new ImageIcon(AssetPaths.MUSIC_ON);
        musicOff = new ImageIcon(AssetPaths.MUSIC_OFF);

        menuB1.addActionListener(this);
        menuB2.addActionListener(this);
        menuB3.addActionListener(this);
        menuB4.addActionListener(this);

        musicLabel.setIcon(musicOn);

        musicLabel.addMouseListener(this);
        backLabel.addMouseListener(this);

        initialCardCount = 1;
        initialCardCount2 = 1;

        bet = 0;

        enabled = false;
        enabled2 = false;

        running = true;
        isRunning = true;

        refreshed = true;

        newGame = true;

        changeableWhite = true;
        changeableGreen = false;
        changeableRed = false;

        playerWon = false;
        next = false;

        rankingArea.setFocusable(false);
        rankingArea.setEditable(false);
        rankingArea.setForeground(Color.WHITE);
        rankingArea.setBackground(new Color(1f, 1f, 1f, 0.2f));
        rankingArea.setLineWrap(true);
        rankingArea.setWrapStyleWord(true);

        rankingArea.setFont(
                new Font(
                        "Algerian",
                        Font.BOLD,
                        scale(50)
                )
        );

        rankingArea.setBorder(
                BorderFactory.createLineBorder(
                        Color.WHITE,
                        Math.max(1, scale(3)),
                        true
                )
        );

        add(menuB1);
        add(menuB2);
        add(menuB3);
        add(menuB4);

        add(musicLabel);
        add(rankingArea);
        add(backLabel);

        updateImages();
        updateFonts();

        layoutMenu();
        layoutLeaderboard();
        layoutCards();

        updateScreenVisibility();

        addComponentListener(new ComponentAdapter() {

            @Override
            public void componentResized(ComponentEvent e) {
                updateScale();
            }
        });
    }

    public int scale(int value) {
        return (int)Math.round(value * scaleFactor);
    }

    private void updateScaleFactor(int width, int height) {
        double scaleX = (double) width / BASE_WIDTH;
        double scaleY = (double) height / BASE_HEIGHT;

        scaleFactor = Math.min(scaleX, scaleY);

        scaleFactor = Math.max(0.5, scaleFactor);
    }


    private void updateScale() {
        int width = getWidth();
        int height = getHeight();

        if(width <= 0 || height <= 0) {
            return;
        }

        updateScaleFactor(width * 2, height * 2);

        updateImages();
        updateFonts();

        layoutMenu();
        layoutLeaderboard();
        layoutCards();

        revalidate();
        repaint();
    }

    private void updateImages() {
        int width = getWidth() > 0
                ? getWidth()
                : screenWidth / 2;

        int height = getHeight() > 0
                ? getHeight()
                : screenHeight / 2;

        BG = new ImageIcon(AssetPaths.MENU_BACKGROUND)
                .getImage()
                .getScaledInstance(
                        width,
                        height,
                        Image.SCALE_SMOOTH
                );

        table = new ImageIcon(AssetPaths.GAME_BACKGROUND)
                .getImage()
                .getScaledInstance(
                        width,
                        height,
                        Image.SCALE_SMOOTH
                );

        Image originalTitle =
                new ImageIcon(AssetPaths.TITLE).getImage();

        titleImage = originalTitle.getScaledInstance(
                scale(originalTitle.getWidth(null) / 2),
                scale(originalTitle.getHeight(null) / 2),
                Image.SCALE_SMOOTH
        );

        Image originalBackArrow =
                new ImageIcon(AssetPaths.LEFT_ARROW).getImage();

        backArrow = originalBackArrow.getScaledInstance(
                scale(50),
                scale(50),
                Image.SCALE_SMOOTH
        );

        backLabel.setIcon(new ImageIcon(backArrow));

        musicOn = new ImageIcon(
                new ImageIcon(AssetPaths.MUSIC_ON)
                        .getImage()
                        .getScaledInstance(
                                scale(50),
                                scale(50),
                                Image.SCALE_SMOOTH
                        )
        );

        musicOff = new ImageIcon(
                new ImageIcon(AssetPaths.MUSIC_OFF)
                        .getImage()
                        .getScaledInstance(
                                scale(50),
                                scale(50),
                                Image.SCALE_SMOOTH
                        )
        );

        musicLabel.setIcon(
                clip != null && clip.isRunning()
                        ? musicOn
                        : musicOff
        );
    }

    private void updateFonts() {
        rankingArea.setFont(
                new Font(
                        "Algerian",
                        Font.BOLD,
                        scale(70)
                )
        );

        rankingArea.setBorder(
                BorderFactory.createLineBorder(
                        Color.WHITE,
                        Math.max(1, scale(3)),
                        true
                )
        );
    }

    private void updateScreenVisibility() {
        boolean isMenu = STATE == 0;
        boolean isLeaderboard = STATE == 2;

        menuB1.setVisible(isMenu);
        menuB2.setVisible(isMenu);
        menuB3.setVisible(isMenu);
        menuB4.setVisible(isMenu);

        musicLabel.setVisible(isMenu);

        rankingArea.setVisible(isLeaderboard);
        backLabel.setVisible(isLeaderboard);
    }

    private void layoutMenu() {
        int width = getWidth();
        int height = getHeight();

        if(width <= 0 || height <= 0) {
            return;
        }

        int margin = scale(30);
        int buttonWidth = Math.min(scale(600), width - 2 * margin);

        int gap = scale(15);
        int buttonHeight = scale(60);

        if(buttonWidth <= 0 || buttonHeight <= 0) {
            return;
        }

        int totalHeight = 4 * buttonHeight + 3 * gap;
        int startY = (height - totalHeight) / 2;
        int startX = (width - buttonWidth) / 2;

        PokerButton[] buttons = {menuB1, menuB2, menuB3, menuB4};

        for(int i = 0; i < buttons.length; ++i) {
            buttons[i].setBounds(
                    startX,
                    startY + i *(buttonHeight + gap),
                    buttonWidth,
                    buttonHeight
            );

            fitButtonFont(buttons[i]);
        }

        int musicSize = scale(70);
        musicLabel.setBounds(
                width - margin - musicSize,
                height - margin - musicSize,
                musicSize,
                musicSize
        );
    }

    private void fitButtonFont(PokerButton button) {
        String text = button.getText();

        if(text == null || text.isEmpty()) {
            return;
        }

        int maxWidth = button.getWidth() - scale(30);
        int maxHeight = button.getHeight() - scale(10);

        int fontSize = Math.max(10, scale(40));

        Font font;

        do {
            font = new Font("Algerian", Font.ITALIC | Font.BOLD, fontSize);
            FontMetrics metrics = button.getFontMetrics(font);

            if(metrics.stringWidth(text) <= maxWidth
                    && metrics.getHeight() <= maxHeight) {
                break;
            }

            --fontSize;
        } while(fontSize > 10);

        button.setFont(font);
    }

    private void configureHoverEffect(PokerButton button) {
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setForeground(Color.ORANGE);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setForeground(Color.WHITE);
            }
        });
    }

    private void layoutCards() {
        int width = getWidth();
        int height = getHeight();

        if(width <= 0 || height <= 0) {
            return;
        }

        int cardWidth = scale(65);
        int cardHeight = scale(90);

        int spacing = scale(10);

        int totalWidth = cardWidth * 5 + spacing * 4;

        int startX =(width - totalWidth) / 2;

        int playerY = height * 60 / 100 - cardHeight / 2;

        PokerCard[] cards = {c1, c2, c3, c4, c5};

        for(int i = 0; i < cards.length; ++i) {
            if(cards[i] != null) {
                cards[i].setBounds(
                        startX + i *(cardWidth + spacing),
                        playerY,
                        cardWidth,
                        cardHeight
                );
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        GraphicsQuality.enable(g);

        if(STATE == 0) {
            menu(g);

        }
        else if(STATE == 1) {
            try {
                play(g);
            } catch(InterruptedException e) {
                Thread.currentThread().interrupt();
                LOGGER.log(Level.WARNING, "Poker rendering was interrupted.", e);
            }
        }
        else if(STATE == 3) {
            multiplayer(g);
        }
        else if(STATE == 2) {
            leaderboard(g);
        }
    }

    public void refresh(Player g1, Player g2, Dealer r) {
        round.reset(g1, g2, r);
        bet = round.pot();
    }

    public void menu(Graphics g) {
        Graphics2D g2 =(Graphics2D) g;
        g2.drawImage(
                BG,
                0,
                0,
                getWidth(),
                getHeight(),
                this
        );
        g2.drawImage(
                titleImage,
               (getWidth() - titleImage.getWidth(null)) / 2,
                scale(35),
                this
        );
    }

    public void play(Graphics g) throws InterruptedException {
        singlePlayerController.render(g);

        if(roundEnding && roundWon) {
            showPlayerWin(g);
        }
    }

    public void finishRound(boolean won) {
        SwingUtilities.invokeLater(() -> {
            if(roundEnding) {
                return;
            }
            roundEnding = true;
            roundWon = won;
            playerWon = won;
            refreshed = false;

            if(won && clip2 != null) {
                clip2.setFramePosition(0);
                clip2.start();
            }

            removeDrawnCards();
            repaint();

            roundEndTimer = new Timer(3500, event -> {
                roundEnding = false;
                roundWon = false;
                playerWon = false;
                enabled = false;
                enabled2 = false;
                running = false;
                bet = 0;
                STATE = 0;
                updateScreenVisibility();
                removeDrawnCards();
                revalidate();
                repaint();

                if(roundEndTimer != null) {
                    roundEndTimer.stop();
                }
                if(clip2 != null && clip2.isRunning()) {
                    clip2.stop();
                    clip2.setFramePosition(0);
                }
            });
            roundEndTimer.setRepeats(false);
            roundEndTimer.start();
        });
    }

    public void showPlayerWin(Graphics g) {
        int width = getWidth();
        int height = getHeight();

        int gifWidth = scale(250);
        int gifHeight = scale(250);

        g.drawImage(
                winText,
                width / 2 - scale(250),
                scale(50),
                scale(500),
                scale(70),
                this
        );

        g.drawImage(
                winGif,
                width / 2 - gifWidth - scale(20),
                height / 2 - gifHeight / 2,
                gifWidth,
                gifHeight,
                this
        );

        g.drawImage(
                winGif,
                width / 2 - gifWidth / 2,
                height / 2 - gifHeight / 2,
                gifWidth,
                gifHeight,
                this
        );

        g.drawImage(
                winGif,
                width / 2 + scale(20),
                height / 2 - gifHeight / 2,
                gifWidth,
                gifHeight,
                this
        );
    }

    public void multiplayer(Graphics g) {
        multiplayerController.render(g);

        if(roundEnding && roundWon) {
            showPlayerWin(g);
        }
    }

    public long drawSetup() {
        while(true) {
            String input = JOptionPane.showInputDialog(
                    this, 
                    "YOU START!!!\nEnter bet into the pot:"
            );
            if(input == null) {
                return 0;
            }

            try {
                long amount = Long.parseLong(input);
                if(amount > 0 && amount <= player1.chips) {
                    return amount;
                }
            } catch(NumberFormatException ignored) {}

            JOptionPane.showMessageDialog(
                    this,
                    "Niepoprawna wartość zakładu.",
                    "Niepoprawna wartość",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public void drawFlippedCards(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;

        Image cardBack = new ImageIcon(AssetPaths.CARD_BACK).getImage();

        int cardWidth = scale(65);
        int cardHeight = scale(90);
        int spacing = scale(10);

        int totalWidth = cardWidth * 5 + spacing * 4;
        int startX = (getWidth() - totalWidth) / 2;

        int y = getHeight() * 40 / 100 - cardHeight / 2;

        for(int i = 0; i < 5; ++i) {
            g2.drawImage(
                    cardBack,
                    startX + i * (cardWidth + spacing),
                    y,
                    cardWidth,
                    cardHeight,
                    this
            );
        }
    }

    public void drawOpponentCards(Graphics g, Player player) {
        Graphics2D g2 =(Graphics2D) g;

        int cardWidth = scale(65);
        int cardHeight = scale(90);
        int spacing = scale(10);

        int totalWidth = cardWidth * 5 + spacing * 4;
        int startX =(getWidth() - totalWidth) / 2;

        int y = getHeight() * 40 / 100 - cardHeight / 2;

        for(int i = 0; i < 5; ++i) {
            if(player == null || i >= player.hand.size()) {
                g2.drawImage(
                        new ImageIcon(AssetPaths.CARD_BACK).getImage(),
                        startX + i * (cardWidth + spacing),
                        y,
                        cardWidth,
                        cardHeight,
                        this
                );
                continue;
            }

            Image cardImage = new ImageIcon(
                    AssetPaths.card(player.hand.get(i))
            ).getImage();

            g2.drawImage(
                    cardImage,
                    startX + i * (cardWidth + spacing),
                    y,
                    cardWidth,
                    cardHeight,
                    this
            );
        }
    }

    public void drawPlayerCards(Graphics g, Player player) {
        Graphics2D g2 = (Graphics2D) g;

        int cardWidth = scale(65);
        int cardHeight = scale(90);
        int spacing = scale(10);

        int totalWidth = cardWidth * 5 + spacing * 4;
        int startX =(getWidth() - totalWidth) / 2;

        int y = getHeight() * 60 / 100 - cardHeight / 2;

        for(int i = 0; i < 5; ++i) {
            if(player == null || i >= player.hand.size()) {
                g2.drawImage(
                        new ImageIcon(AssetPaths.CARD_BACK).getImage(),
                        startX + i * (cardWidth + spacing),
                        y,
                        cardWidth,
                        cardHeight,
                        this
                );
                continue;
            }

            Image cardImage = new ImageIcon(
                    AssetPaths.card(player.hand.get(i))
            ).getImage();

            g2.drawImage(
                    cardImage,
                    startX + i * (cardWidth + spacing),
                    y,
                    cardWidth,
                    cardHeight,
                    this
            );
        }
    }

    public void removeDrawnCards() {
        if(c1 != null) {
            this.remove(c1);
        }
        if(c2 != null) {
            this.remove(c2);
        }
        if(c3 != null) {
            this.remove(c3);
        }
        if(c4 != null) {
            this.remove(c4);
        }
        if(c5 != null) {
            this.remove(c5);
        }

        c1 = null;
        c2 = null;
        c3 = null;
        c4 = null;
        c5 = null;

        revalidate();
        repaint();
    }

    public void leaderboard(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;

        g2.drawImage(
                BG,
                0,
                0,
                getWidth(),
                getHeight(),
                this
        );

        String heading = "LEADERBOARD";
        int headingSize = Math.max(24, scale(80));
        int maxHeadingWidth = getWidth() - 2 * Math.max(scale(30), getWidth() / 12);

        do {
            g2.setFont(new Font("Algerian", Font.ITALIC | Font.BOLD, headingSize));
            if(g2.getFontMetrics().stringWidth(heading) <= maxHeadingWidth) {
                break;
            }
            --headingSize;
        } while(headingSize > 24);

        FontMetrics metrics = g2.getFontMetrics();

        g2.setColor(Color.ORANGE);

        int x = (getWidth() - metrics.stringWidth(heading)) / 2;

        g2.drawString(
                heading,
                x,
                Math.max(metrics.getAscent(), scale(120))
        );
    }

    public void exitApplication() {
        System.exit(0);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if(e.getSource() == menuB1) {
            STATE = 1;

            refreshed = true;
            updateScreenVisibility();
            revalidate();
            repaint();
            paintImmediately(0, 0, getWidth(), getHeight());
            SwingUtilities.invokeLater(singlePlayerController::startRound);
        }
        else if(e.getSource() == menuB2) {
            try {
                new LeaderboardService();

                rankingArea.setText(LeaderboardService.result);

                STATE = 2;
                updateScreenVisibility();
                layoutLeaderboard();
                revalidate();
                repaint();

            } catch(RuntimeException exception) {
                LOGGER.log(Level.SEVERE, "Unable to load leaderboard.", exception);

                JOptionPane.showMessageDialog(
                        this,
                        "Unable to load leaderboard.",
                        "Database error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
        else if(e.getSource() == menuB3) {
            STATE = 3;

            refreshed = true;

            newGame = true;
        }
        else if(e.getSource() == menuB4) {
            exitApplication();
        }

        updateScreenVisibility();

        revalidate();
        repaint();
        SwingUtilities.invokeLater(() -> {
            revalidate();
            repaint();
        });
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if(e.getSource() == musicLabel) {
            if(clip.isRunning()) {
                musicLabel.setIcon(musicOff);

                clip.stop();

            }
            else {
                musicLabel.setIcon(musicOn);

                clip.start();
            }
        }

        if(e.getSource() == backLabel) {
            if(STATE == 2) {
                STATE = 0;

                updateScreenVisibility();

                revalidate();
                repaint();
            }
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {}

    @Override
    public void mouseReleased(MouseEvent e) {}

    @Override
    public void mouseEntered(MouseEvent e) {}

    @Override
    public void mouseExited(MouseEvent e) {}
}