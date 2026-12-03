package server_client_test;
import org.junit.jupiter.api.Test;
import server_client.ClientThread1;

import java.io.*;
import java.net.Socket;

import static org.mockito.Mockito.*;

class ClientThread1Test {
    @Test
    void run() throws IOException {
        Socket clientSocket = mock(Socket.class);
        mock(PrintWriter.class);
        BufferedReader in = mock(BufferedReader.class);
        mock(ObjectOutputStream.class);
        mock(ObjectInputStream.class);
        when(in.readLine()).thenReturn("1");
        when(clientSocket.getInputStream()).thenReturn(mock(InputStream.class));
        when(clientSocket.getOutputStream()).thenReturn(mock(OutputStream.class));
        ClientThread1 clientThread1 = new ClientThread1(clientSocket);
        clientThread1.start();
        clientThread1.interrupt();
    }
}