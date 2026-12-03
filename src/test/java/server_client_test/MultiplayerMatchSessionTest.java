package server_client_test;

import console.Player;
import org.junit.jupiter.api.Test;
import server_client.MultiplayerMatchSession;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class MultiplayerMatchSessionTest {
    @Test
    void callExchangeCheckAndShowdownCompleteSequentially() throws Exception {
        try(ServerSocket listener = new ServerSocket(0, 2, InetAddress.getLoopbackAddress());
            Socket clientOne = new Socket(InetAddress.getLoopbackAddress(), listener.getLocalPort());
            Socket serverOne = listener.accept();
            Socket clientTwo = new Socket(InetAddress.getLoopbackAddress(), listener.getLocalPort());
            Socket serverTwo = listener.accept()) {
            clientOne.setSoTimeout(5000);
            clientTwo.setSoTimeout(5000);
            serverOne.setSoTimeout(5000);
            serverTwo.setSoTimeout(5000);

            Thread session = new Thread(
                    new MultiplayerMatchSession(serverOne, serverTwo),
                    "test-multiplayer-session"
            );
            session.start();

            try(ObjectOutputStream out1 = new ObjectOutputStream(clientOne.getOutputStream());
                ObjectInputStream in1 = new ObjectInputStream(clientOne.getInputStream());
                ObjectOutputStream out2 = new ObjectOutputStream(clientTwo.getOutputStream());
                ObjectInputStream in2 = new ObjectInputStream(clientTwo.getInputStream())) {

                assertEquals("1", readString(in1));
                assertEquals("2", readString(in2));

                Player player1 = new Player("First", 1000);
                Player player2 = new Player("Second", 1000);
                out1.writeObject(player1);
                out1.flush();
                out2.writeObject(player2);
                out2.flush();

                assertEquals("Second", readPlayer(in1).name);
                player1 = readPlayer(in1);
                assertEquals("First", player1.name);
                Set<String> initialHand = handCards(player1);
                assertEquals(5, initialHand.size());

                assertEquals("First", readPlayer(in2).name);
                player2 = readPlayer(in2);
                assertEquals("Second", player2.name);
                assertEquals(5, player2.hand.size());
                assertEquals("OPEN", readString(in1));
                assertEquals("WAIT", readString(in2));

                out1.writeObject("OPEN 100");
                out1.flush();
                assertEquals("TURN_CRF 100 100", readString(in2));
                out2.writeObject("CALL");
                out2.flush();
                assertEquals("EXCHANGE", readString(in1));
                assertEquals("EXCHANGE", readString(in2));

                player1.discardCards(new boolean[]{true, true, true, true, true});
                player2.discardCards(new boolean[]{true, true, true, true, true});
                out1.reset();
                out1.writeObject(player1);
                out1.flush();
                out2.reset();
                out2.writeObject(player2);
                out2.flush();

                player1 = readPlayer(in1);
                player2 = readPlayer(in2);
                assertEquals(5, player1.hand.size());
                assertEquals(5, player2.hand.size());
                Set<String> exchangedHand = handCards(player1);
                assertTrue(java.util.Collections.disjoint(initialHand, exchangedHand),
                        "A full discard should deal an entirely new hand.");

                assertEquals("ROUND2", readString(in1));
                assertEquals("WAIT_ROUND2", readString(in2));
                out1.writeObject("CHECK");
                out1.flush();
                assertEquals("TURN_CHECK", readString(in2));
                out2.writeObject("CHECK");
                out2.flush();

                String result1 = readString(in1);
                String result2 = readString(in2);
                assertEquals(result1, result2);
                assertTrue(result1.matches("RESULT [012]"));
                assertEquals("Second", readPlayer(in1).name);
                assertEquals("First", readPlayer(in2).name);

                out1.writeObject("ROUND_COMPLETE");
                out1.flush();
                out2.writeObject("ROUND_COMPLETE");
                out2.flush();
            } finally {
                session.join(5000);
            }
            assertFalse(session.isAlive(), "The match session should finish after both acknowledgements.");
        }
    }

    private static String readString(ObjectInputStream input) throws Exception {
        return assertInstanceOf(String.class, input.readObject());
    }

    private static Player readPlayer(ObjectInputStream input) throws Exception {
        return assertInstanceOf(Player.class, input.readObject());
    }

    private static Set<String> handCards(Player player) {
        Set<String> cards = new HashSet<>();
        player.hand.forEach(card -> cards.add(card.toString()));
        return cards;
    }
}