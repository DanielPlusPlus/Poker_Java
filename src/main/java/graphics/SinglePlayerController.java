package graphics;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.FontMetrics;

import javax.swing.ImageIcon;

final class SinglePlayerController {
    private final PokerPanel panel;
    private final SinglePlayerRoundCoordinator coordinator;
    private boolean roundStarted;
    private Image table;

    SinglePlayerController(PokerPanel panel) {
        this.panel = panel;

        this.coordinator = new SinglePlayerRoundCoordinator(
                panel,
                new BettingDialog(panel)
        );

        updateTableImage();
    }

    private void updateTableImage() {
        int width = panel.getWidth() > 0
                ? panel.getWidth()
                : PokerPanel.BASE_WIDTH / 2;

        int height = panel.getHeight() > 0
                ? panel.getHeight()
                : PokerPanel.BASE_HEIGHT / 2;

        table = (panel.table != null
                ? panel.table
                : new ImageIcon(AssetPaths.GAME_BACKGROUND).getImage())
                .getScaledInstance(width, height, Image.SCALE_SMOOTH);
    }

    void render(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics;

        drawTable(g);
        drawCards(g);
    }

    private void drawTable(Graphics2D g) {
        int width = panel.getWidth();
        int height = panel.getHeight();

        if(table == null ||
                table.getWidth(null) != width ||
                table.getHeight(null) != height) {
            updateTableImage();
        }

        g.drawImage(
                table,
                0,
                0,
                null
        );

        drawSeat(
                g,
                Color.RED,
                "AI",
                panel.scale(50)
        );

        drawSeat(
                g,
                Color.BLUE,
                panel.player1.name,
                height - panel.scale(150)
        );

        g.setFont(new Font(
                "Algerian",
                Font.PLAIN,
                panel.scale(40)
        ));

        g.setColor(Color.WHITE);

        g.drawString(
                "Pot: " + panel.bet,
                panel.scale(10),
                panel.scale(50)
        );

        g.drawString(
                Long.toString(panel.player1.chips),
                width / 2 + panel.scale(110),
                height - panel.scale(90)
        );
    }

    private void drawSeat(
            Graphics2D g,
            Color color,
            String name,
            int y
    ) {
        int seatSize = panel.scale(100);
        int x = panel.getWidth() / 2 - seatSize / 2;

        g.setColor(color);
        g.fillOval(x, y, seatSize, seatSize);

        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(panel.scale(3)));
        g.drawOval(x, y, seatSize, seatSize);

        g.setFont(new Font(
                "Algerian",
                Font.PLAIN,
                panel.scale(25)
        ));

        FontMetrics metrics = g.getFontMetrics();

        int textX = x + (seatSize - metrics.stringWidth(name)) / 2;

        g.drawString(
                name,
                textX,
                y + panel.scale(60)
        );
    }

    private void drawCards(Graphics2D g) {
        if(panel.enabled2) {
            panel.drawOpponentCards(g, panel.player2);
            panel.drawPlayerCards(g, panel.player1);
        } else if(panel.enabled) {
            panel.drawFlippedCards(g);
            panel.drawPlayerCards(g, panel.player1);
        }
    }

    void startRound() {
        if(PokerPanel.STATE != 1 || roundStarted || !panel.refreshed) {
            return;
        }

        roundStarted = true;
        Thread roundThread = new Thread(() -> {
            coordinator.play();
            roundStarted = false;
        }, "single-player-round");

        roundThread.start();
    }
}