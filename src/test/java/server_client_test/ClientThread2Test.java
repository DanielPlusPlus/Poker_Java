package server_client_test;
import console.Player;
import console.Dealer;
import org.junit.jupiter.api.Test;
import server_client.Multiplayer;
import server_client.ClientThread2;

import java.io.*;
import java.net.Socket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class ClientThread2Test {
    @Test
    void runTest() throws IOException{
        Socket clientSocket = mock(Socket.class);
        mock(PrintWriter.class);
        BufferedReader in = mock(BufferedReader.class);
        mock(ObjectOutputStream.class);
        mock(ObjectInputStream.class);
        Player player1 = mock(Player.class);
        Player player2 = mock(Player.class);
        Dealer dealer = mock(Dealer.class);
        Multiplayer.player1 = player1;
        Multiplayer.player2 = player2;
        Multiplayer.dealer = dealer;
        Multiplayer.bet = 0;
        Multiplayer.choice1 = 0;
        Multiplayer.choice2 = 0;
        Multiplayer.result = 0;
        when(in.readLine()).thenReturn("2");
        when(clientSocket.getInputStream()).thenReturn(mock(InputStream.class));
        when(clientSocket.getOutputStream()).thenReturn(mock(OutputStream.class));
        ClientThread2 clientThread2 = new ClientThread2(clientSocket);
        clientThread2.start();
        assertEquals(0, Multiplayer.bet);
        assertEquals(0, Multiplayer.choice1);
        assertEquals(0, Multiplayer.choice2);
        assertEquals(0, Multiplayer.result);
        clientThread2.interrupt();
    }
}