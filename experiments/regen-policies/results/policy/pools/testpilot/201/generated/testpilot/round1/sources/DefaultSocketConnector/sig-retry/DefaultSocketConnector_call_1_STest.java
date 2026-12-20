package ch.qos.logback.core.net;

import ch.qos.logback.core.util.DelayStrategy;
import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.Assert.*;

public class DefaultSocketConnector_call_1_STest {

    @Test
    public void testCall() throws Exception {
        // Set up a simple server socket that will accept one connection.
        ServerSocket server = new ServerSocket(0); // 0 => any free port
        int port = server.getLocalPort();

        Thread acceptThread = new Thread(() -> {
            try (Socket ignored = server.accept()) {
                // keep the connection open briefly so the client can verify it
                Thread.sleep(100);
            } catch (IOException | InterruptedException e) {
                // ignore – the test will fail if the connector cannot connect
            }
        });
        acceptThread.start();

        // Use a zero‑delay strategy so the connector does not wait between retries.
        DelayStrategy delay = new FixedDelay(0);
        InetAddress host = InetAddress.getByName("localhost");
        DefaultSocketConnector connector = new DefaultSocketConnector(host, port, delay);

        // The call should succeed and return a connected socket.
        Socket clientSocket = connector.call();
        assertNotNull("Connector should return a non‑null socket", clientSocket);
        assertTrue("Socket should be connected", clientSocket.isConnected());

        // Clean up.
        clientSocket.close();
        server.close();
        acceptThread.join();
    }
}
