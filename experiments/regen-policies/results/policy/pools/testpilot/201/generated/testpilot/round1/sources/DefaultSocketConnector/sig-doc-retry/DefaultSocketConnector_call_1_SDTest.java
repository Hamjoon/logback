package ch.qos.logback.core.net;

import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.ServerSocket;
import java.net.Socket;
import java.net.InetAddress;

/**
 * Tests the {@link DefaultSocketConnector#call()} method.
 * The test starts a {@link ServerSocket} on an arbitrary free port,
 * creates a {@link DefaultSocketConnector} that points to that port,
 * and verifies that {@code call()} returns a connected {@link Socket}
 * without throwing an exception.
 */
public class DefaultSocketConnector_call_1_SDTest {

    @Test
    public void testCall() throws Exception {
        // Arrange: start a server socket on a random free port
        ServerSocket server = new ServerSocket(0);
        try {
            int port = server.getLocalPort();

            // The connector will try to connect to localhost:port with no delay between retries
            DefaultSocketConnector connector = new DefaultSocketConnector(
                    InetAddress.getByName("localhost"),
                    port,
                    new FixedDelay(0)   // no waiting between attempts
            );

            // Act: attempt to obtain a socket (should succeed immediately because the server is listening)
            Socket clientSocket = connector.call();

            try {
                // Assert: the returned socket is non‑null, connected, and points to the expected remote port
                assertNotNull("Connector should return a non‑null Socket", clientSocket);
                assertTrue("Socket should be connected", clientSocket.isConnected());
                assertEquals("Remote port of the socket should match the server port", port, clientSocket.getPort());
            } finally {
                // Clean up the client socket
                clientSocket.close();
            }
        } finally {
            // Clean up the server socket
            server.close();
        }
    }
}
