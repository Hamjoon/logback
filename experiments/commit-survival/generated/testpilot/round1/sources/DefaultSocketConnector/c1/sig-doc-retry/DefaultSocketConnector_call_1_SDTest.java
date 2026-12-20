package ch.qos.logback.core.net;

import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.Assert.*;

public class DefaultSocketConnector_call_1_SDTest {

    @Test
    public void testCall() throws Exception {
        // Set up a server socket that will accept a single connection.
        ServerSocket serverSocket = new ServerSocket(0); // 0 => any free port
        final int port = serverSocket.getLocalPort();

        // Start a thread that will accept the connection after a short pause.
        Thread acceptThread = new Thread(() -> {
            try {
                // Wait a little to make sure the connector has to retry at least once.
                Thread.sleep(100);
                Socket client = serverSocket.accept(); // blocks until connector connects
                // Close the client socket immediately – we only need to prove the connection succeeded.
                client.close();
            } catch (IOException | InterruptedException ignored) {
                // Ignored for test purposes.
            }
        });
        acceptThread.start();

        // The connector will try to connect to the server socket.
        // Use a very short fixed delay so the retry loop does not take long.
        InetAddress address = InetAddress.getByName("localhost");
        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, new FixedDelay(10));

        // The call() method should eventually succeed and return a connected socket.
        Socket socket = connector.call();

        // Verify that a socket was returned and that it reports being connected.
        assertNotNull("Connector should return a non‑null socket", socket);
        assertTrue("Returned socket should be connected", socket.isConnected());

        // Clean up resources.
        socket.close();
        serverSocket.close();
        acceptThread.join();
    }
}
