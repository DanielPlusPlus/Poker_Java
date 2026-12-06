package graphics;

import sql.AccountDeletionService;
import sql.LoginService;
import sql.RegistrationService;

import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.ImageIcon;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class LoginPanel extends JPanel implements ActionListener {
    private static final Logger LOGGER = Logger.getLogger(LoginPanel.class.getName());
    private static final String MENU = "menu";
    private static final String FORM = "form";
    private static final int BASE_WIDTH = 1920;
    private static final int BASE_HEIGHT = 1080;
    private enum Operation {
        LOGIN,
        REGISTER,
        DELETE
    }
    private Operation currentOperation;
    public final JButton loginButton = new JButton("Log in");
    public final JButton registerButton = new JButton("Register");
    public final JButton deleteButton = new JButton("Delete account");
    public final JButton exitButton = new JButton("Exit");
    private final JButton acceptButton = new JButton();
    public final JTextField loginField = new JTextField(30);
    private final JPasswordField passwordField = new JPasswordField(30);
    private final JLabel loginLabel = new JLabel("Enter username:");
    private final JLabel passwordLabel = new JLabel("Enter password:");
    public JLabel backLabel;
    private final CardLayout cards = new CardLayout();
    private final JPanel cardPanel = new JPanel(cards);
    private Image background;
    private Image titleImage;
    private Image backArrow;
    private final int screenWidth;
    private final int screenHeight;
    private double scaleFactor = 1.0;
    private Font font;

    public LoginPanel(int screenWidth, int screenHeight) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;

        updateScaleFactor(screenWidth, screenHeight);

        setPreferredSize(new Dimension(
                screenWidth / 2,
                screenHeight / 2
        ));

        setLayout(new BorderLayout());
        setBackground(Color.BLACK);

        try {
            UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName()
            );
        } catch(ClassNotFoundException | InstantiationException |
                IllegalAccessException | javax.swing.UnsupportedLookAndFeelException exception) {
            LOGGER.log(Level.WARNING, "Could not apply the system look and feel.", exception);
        }

        updateImages();

        backLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                showCard(MENU);
            }
        });

        configureLabels();
        registerActions();

        cardPanel.setOpaque(false);

        cardPanel.add(createMenu(), MENU);
        cardPanel.add(createForm(), FORM);

        add(cardPanel, BorderLayout.CENTER);

        showCard(MENU);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                updateScale();
            }
        });
    }

    private int scale(int value) {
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

        configureLabels();
        updateImages();

        revalidate();
        repaint();
    }

    private void updateImages() {
        background = new ImageIcon(AssetPaths.MENU_BACKGROUND).getImage()
                .getScaledInstance(
                        getWidth() > 0 ? getWidth() : screenWidth / 2,
                        getHeight() > 0 ? getHeight() : screenHeight / 2,
                        Image.SCALE_SMOOTH
                );

        Image originalTitle = new ImageIcon(AssetPaths.TITLE).getImage();
        titleImage = originalTitle.getScaledInstance(
                scale(originalTitle.getWidth(null) / 2),
                scale(originalTitle.getHeight(null) / 2),
                Image.SCALE_SMOOTH
        );

        backArrow = new ImageIcon(AssetPaths.LEFT_ARROW).getImage()
                .getScaledInstance(
                        scale(50),
                        scale(50),
                        Image.SCALE_SMOOTH
                );

        backLabel = new JLabel(new ImageIcon(backArrow));
    }

    private void configureLabels() {
        font = new Font(
                "Algerian",
                Font.PLAIN,
                scale(30)
        );

        loginLabel.setFont(font);
        loginLabel.setForeground(Color.ORANGE);

        passwordLabel.setFont(font);
        passwordLabel.setForeground(Color.ORANGE);
    }

    private void registerActions() {
        loginButton.addActionListener(this);
        registerButton.addActionListener(this);
        deleteButton.addActionListener(this);
        exitButton.addActionListener(this);
        acceptButton.addActionListener(this);
    }

    private JPanel createMenu() {
        JPanel menu = new JPanel(new GridBagLayout());
        menu.setOpaque(false);

        JPanel buttons = new JPanel(new GridBagLayout());
        buttons.setOpaque(false);

        configureButton(loginButton);
        configureButton(registerButton);
        configureButton(deleteButton);
        configureButton(exitButton);

        addButton(buttons, loginButton, 0);
        addButton(buttons, registerButton, 1);
        addButton(buttons, deleteButton, 2);
        addButton(buttons, exitButton, 3);

        menu.add(buttons);

        return menu;
    }

    private void configureButton(JButton button) {
        button.setForeground(Color.BLACK);

        button.setFocusPainted(false);
        button.setFocusable(false);

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                button.setForeground(Color.ORANGE);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setForeground(Color.BLACK);
            }
        });
    }

    private JPanel createForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        configureButton(acceptButton);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);

        fields.add(loginLabel, constraints(0, 0));
        fields.add(loginField, constraints(1, 0));

        fields.add(passwordLabel, constraints(0, 1));
        fields.add(passwordField, constraints(1, 1));

        fields.add(backLabel, constraints(0, 2));
        fields.add(acceptButton, constraints(1, 2));

        form.add(fields);

        return form;
    }

    private void addButton(JPanel panel, JButton button, int row) {
        GridBagConstraints gbc = constraints(0, row);

        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.insets = new Insets(
                scale(6),
                scale(6),
                scale(6),
                scale(6)
        );

        panel.add(button, gbc);
    }

    private GridBagConstraints constraints(int column, int row) {
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = column;
        gbc.gridy = row;

        gbc.weightx = 1;
        gbc.weighty = 1;

        gbc.insets = new Insets(
                scale(8),
                scale(8),
                scale(8),
                scale(8)
        );

        gbc.anchor = GridBagConstraints.CENTER;

        return gbc;
    }

    private void showCard(String card) {
        if(card.equals(MENU)) {
            clearFields();
        }

        cards.show(cardPanel, card);

        revalidate();
        repaint();
    }

    private void clearFields() {
        loginField.setText("");
        passwordField.setText("");
    }

    private void openForm(Operation operation) {
        currentOperation = operation;

        switch(operation) {
            case LOGIN:
                acceptButton.setText("Log in");
                break;
            case REGISTER:
                acceptButton.setText("Register");
                break;
            case DELETE:
                acceptButton.setText("Delete account");
                break;
        }

        clearFields();
        showCard(FORM);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        GraphicsQuality.enable(graphics);

        graphics.drawImage(
                background,
                0,
                0,
                getWidth(),
                getHeight(),
                this
        );

        graphics.drawImage(
                titleImage,
                (getWidth() - titleImage.getWidth(null)) / 2,
                scale(65),
                this
        );
    }

    private void authenticate() throws UnsupportedAudioFileException,
                                       IOException,
                                       LineUnavailableException,
                                       InterruptedException {
        LoginService service = new LoginService(
                loginField.getText(), 
                new String(passwordField.getPassword()), 
                this
        );

        if(service.id != -1) {
            java.awt.Window window =
                    SwingUtilities.getWindowAncestor(this);

            if(window != null) {
                window.dispose();
            }

            new PokerFrame(service.id);
        }
    }

    private void registerAccount() {
        new RegistrationService(
                loginField.getText(), 
                new String(passwordField.getPassword()), 
                this
        );
    }

    private void deleteAccount() {
        new AccountDeletionService(
                loginField.getText(), 
                new String(passwordField.getPassword()), 
                this
        );
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        Object source = event.getSource();

        try {
            if (source == loginButton) {
                openForm(Operation.LOGIN);
            }
            else if (source == registerButton) {
                openForm(Operation.REGISTER);
            }
            else if (source == deleteButton) {
                openForm(Operation.DELETE);
            }
            else if (source == exitButton) {
                System.exit(0);
            }
            else if (source == acceptButton) {
                switch (currentOperation) {
                    case LOGIN:
                        authenticate();
                        break;
                    case REGISTER:
                        registerAccount();
                        break;
                    case DELETE:
                        deleteAccount();
                        break;
                }
            }
        } catch (
                UnsupportedAudioFileException |
                IOException |
                LineUnavailableException exception
        ) {
            LOGGER.log(Level.SEVERE, "Unable to start the poker window.", exception);
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to start the poker window.",
                    "Startup error",
                    JOptionPane.ERROR_MESSAGE
            );
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            LOGGER.log(Level.WARNING, "Poker window startup was interrupted.", exception);
            JOptionPane.showMessageDialog(
                    this,
                    "Poker window startup was interrupted.",
                    "Startup interrupted",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }
}