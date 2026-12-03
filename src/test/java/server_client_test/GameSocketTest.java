package server_client_test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import server_client.GameSocket;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.io.IOException;
import java.net.Socket;

class GameSocketTest {
    private GameSocket socketHP;
    private Socket socket;

    @BeforeEach
    void setUp() {
        socketHP = new GameSocket();
        socket = mock(Socket.class);
        socketHP.socket = socket;
    }

    @Test
    void acceptsValidHostAndPort() {
        new GameSocket("127.0.0.1", 12345);
    }

    @Test
    void rejectsInvalidHostAndPort() {
        assertThrows(IllegalArgumentException.class, () -> new GameSocket(" ", 12345));
        assertThrows(IllegalArgumentException.class, () -> new GameSocket("localhost", 0));
        assertThrows(IllegalArgumentException.class, () -> new GameSocket("localhost", 65536));
    }

    @Test
    void end() throws IOException {
        socketHP.end();

        verify(socket, times(1)).close();
    }
}