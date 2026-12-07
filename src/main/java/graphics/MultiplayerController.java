package graphics;

import javax.swing.JOptionPane;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.io.EOFException;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.ImageIcon;
import javax.swing.SwingUtilities;

final class MultiplayerController {
    private static final Logger LOGGER = Logger.getLogger(MultiplayerController.class.getName());
    private final PokerPanel panel;
    private final MultiplayerRoundCoordinator coordinator;
    private boolean roundStarted;
    private Image table;
    private String statusText = "Waiting for the server...";

    MultiplayerController(PokerPanel panel) {
        this.panel = panel;
        this.coordinator = new MultiplayerRoundCoordinator(panel, new BettingDialog(panel));
        updateTableImage();
    }

    private void updateTableImage() {
        int width = panel.getWidth() > 0 ? panel.getWidth() : PokerPanel.BASE_WIDTH / 2;
        int height = panel.getHeight() > 0 ? panel.getHeight() : PokerPanel.BASE_HEIGHT / 2;
        table = (panel.table != null
                ? panel.table
                : new ImageIcon(AssetPaths.GAME_BACKGROUND).getImage())
                .getScaledInstance(width, height, Image.SCALE_SMOOTH);
    }

    void render(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            GraphicsQuality.enable(g);

            drawTable(g);
            drawCards(g);
        } finally {
            g.dispose();
        }
        startRoundWhenReady();
    }

    void setStatusWaiting() {
        statusText = "Waiting";
        SwingUtilities.invokeLater(panel::repaint);
    }

    private void drawTable(Graphics2D g) {
        int width = panel.getWidth();
        int height = panel.getHeight();
        if(table == null || table.getWidth(null) != width || table.getHeight(null) != height) {
            updateTableImage();
        }
        g.drawImage(table, 0, 0, null);
        drawSeat(g, Color.magenta, panel.gameSocket.opponent == null ? "Opponent" : panel.gameSocket.opponent.name,
                panel.scale(50));
        drawSeat(g, Color.blue, panel.gameSocket.player == null ? "Player" : panel.gameSocket.player.name,
                height - panel.scale(150));
        g.setFont(new Font("Algerian", Font.PLAIN, panel.scale(40)));
        g.setColor(Color.WHITE);
        g.drawString("Pot: " + panel.gameSocket.bet, panel.scale(10), panel.scale(50));
        g.setFont(new Font("Algerian", Font.PLAIN, panel.scale(25)));
        g.drawString(statusText,
                panel.scale(10),
                height - panel.scale(20));
        if(panel.gameSocket.player != null) {
            g.drawString(Long.toString(panel.gameSocket.player.chips),
                    width / 2 + panel.scale(110),
                    height - panel.scale(90));
        }
    }

    private void drawSeat(Graphics2D g, Color color, String name, int y) {
        int seatSize = panel.scale(100);
        int x = panel.getWidth() / 2 - seatSize / 2;
        g.setColor(color);
        g.fillOval(x, y, seatSize, seatSize);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(panel.scale(3)));
        g.drawOval(x, y, seatSize, seatSize);
        g.setFont(new Font("Algerian", Font.PLAIN, panel.scale(25)));
        FontMetrics metrics = g.getFontMetrics();
        g.drawString(name, x + (seatSize - metrics.stringWidth(name)) / 2, y + panel.scale(60));
    }

    private void drawCards(Graphics2D g) {
        if(panel.gameSocket.player == null || panel.gameSocket.opponent == null) {
            return;
        }
        if(panel.enabled2) {
            panel.drawOpponentCards(g, panel.gameSocket.opponent);
            panel.drawPlayerCards(g, panel.gameSocket.player);
        }
        else if(panel.enabled) {
            panel.drawFlippedCards(g);
            panel.drawPlayerCards(g, panel.gameSocket.player);
        }
    }

    private void startRoundWhenReady() {
        if(roundStarted || !panel.newGame) {
            return;
        }
        roundStarted = true;
        panel.newGame = false;
        Thread roundThread = new Thread(this::runRound, "multiplayer-round");
        roundThread.start();
    }

    private void runRound() {
        try {
            SwingUtilities.invokeLater(() -> {
                statusText = "Waiting for the second player...";
                panel.repaint();
            });
            coordinator.connect();
            SwingUtilities.invokeLater(() -> {
                statusText = "";
                panel.repaint();
            });
            coordinator.play();
        } catch(EOFException exception) {
            panel.gameSocket.end();
            if(coordinator.completedNormally()) {
                LOGGER.log(Level.FINE, "Multiplayer connection closed after the round completed.", exception);
            }
            else {
                showConnectionError(exception);
            }
        } catch(IOException | ClassNotFoundException exception) {
            panel.gameSocket.end();
            showConnectionError(exception);
        } finally {
            roundStarted = false;
            panel.newGame = false;
        }
    }

    private void showConnectionError(Exception exception) {
        LOGGER.log(Level.SEVERE, "Multiplayer connection failed.", exception);
        JOptionPane.showMessageDialog(
                panel,
                "Multiplayer connection failed: "
                        + (exception.getMessage() == null
                                ? exception.getClass().getSimpleName()
                                : exception.getMessage()),
                "Multiplayer error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}