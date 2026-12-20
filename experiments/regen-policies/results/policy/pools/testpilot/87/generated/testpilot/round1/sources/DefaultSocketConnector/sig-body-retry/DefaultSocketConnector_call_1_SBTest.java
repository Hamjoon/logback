package ch.qos.logback.core.net;

import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

/**
 * Tests the {@link DefaultSocketConnector#call()} method.
 * <p>
 * The test starts a {@link ServerSocket} after a short delay so that the first
 * connection attempt made by {@link DefaultSocketConnector} fails. The connector
 * should then retry (using a zero‑delay strategy) and eventually obtain a
 * non‑null {@link Socket} that is connected to the server.
 * </p>
 */
public class DefaultSocketConnector_call_1_SBTest {

    @Test
    public void testCallRetriesUntilSuccess() throws Exception {
        // --------------------------------------------------------------------
        // 1. Choose a free port but do NOT bind a server socket yet.
        // --------------------------------------------------------------------
        int freePort = findFreePort();

        // --------------------------------------------------------------------
        // 2. Build the connector with a zero‑delay strategy so the test runs fast.
        // --------------------------------------------------------------------
        InetAddress localhost = InetAddress.getByName("127.0.0.1");
        DefaultSocketConnector connector = new DefaultSocketConnector(
                localhost,
                freePort,
                new FixedDelay(0)          // no waiting between retries
        );

        // --------------------------------------------------------------------
        // 3. Start a thread that will bind a ServerSocket after a tiny pause.
        // --------------------------------------------------------------------
        ServerSocket serverSocket = new ServerSocket(); // not bound yet
        Executors.newSingleThreadScheduledExecutor()
                .schedule(() -> {
                    try {
                        serverSocket.bind(new java.net.InetSocketAddress(localhost, freePort));
                    } catch (IOException e) {
                        // If binding fails the test will also fail later.
                        throw new RuntimeException(e);
                    }
                }, 100, TimeUnit.MILLISECONDS); // bind after 100 ms

        // --------------------------------------------------------------------
        // 4. Execute the method under test.
        // --------------------------------------------------------------------
        Socket clientSocket = connector.call();

        // --------------------------------------------------------------------
        // 5. Verify that a socket was returned and that it is connected.
        // --------------------------------------------------------------------
        assertNotNull("Connector should return a non‑null socket", clientSocket);
        assertTrue("Returned socket should be connected", clientSocket.isConnected());

        // --------------------------------------------------------------------
        // 6. Accept the connection on the server side to prove the handshake.
        // --------------------------------------------------------------------
        serverSocket.setSoTimeout(2000); // safety net
        Socket serverSide = serverSocket.accept(); // blocks until client connects
        assertNotNull("Server should have accepted a connection", serverSide);
        assertTrue("Server side socket should be connected", serverSide.isConnected());

        // --------------------------------------------------------------------
        // 7. Clean up resources.
        // --------------------------------------------------------------------
        clientSocket.close();
        serverSide.close();
        serverSocket.close();
    }

    /**
     * Finds a free TCP port on the local machine.
     *
     * @return an available port number
     * @throws IOException if the temporary socket cannot be created
     */
    private static int findFreePort() throws IOException {
        try (ServerSocket tmp = new ServerSocket(0)) {
            return tmp.getLocalPort();
        }
    }
}
