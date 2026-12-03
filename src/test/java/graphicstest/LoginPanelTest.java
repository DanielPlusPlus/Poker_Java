package graphicstest;

import graphics.LoginPanel;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import java.awt.Dimension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class LoginPanelTest {
    @Test
    void createsMenuControlsAndUsesHalfScreenPreferredSize() {
        LoginPanel panel = new LoginPanel(1600, 900);

        assertEquals(new Dimension(800, 450), panel.getPreferredSize());
        assertEquals("Log in", panel.loginButton.getText());
        assertEquals("Register", panel.registerButton.getText());
        assertEquals("Delete account", panel.deleteButton.getText());
        assertEquals("Exit", panel.exitButton.getText());
        assertFalse(panel.loginButton.isFocusable());
        assertEquals(1, panel.getComponentCount());
        assertEquals(JButton.class, panel.loginButton.getClass());
    }
}