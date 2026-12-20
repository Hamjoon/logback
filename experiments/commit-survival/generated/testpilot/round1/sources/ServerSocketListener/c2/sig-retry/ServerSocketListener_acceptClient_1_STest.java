package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Tests the {@link ServerSocketListener#acceptClient()} method.
 *
 * The original test used an outdated API of {@code ServerSocketListener}.
 * This version adapts to the current Logback API:
 * <ul>
 *   <li>The listener now expects a {@link ServerSocket} in its constructor.</li>
 *   <li>The generic type must extend {@link Client}; a tiny concrete
 *       implementation {@code TestClient} is provided for the test.</li>
 *   <li>The abstract {@code createClient} method now receives the remote host
 *       name as the first argument.</li>
 *   <li>Explicit {@code start()} / {@code stop()} calls are not required – the
 *       listener can be used directly after construction.</li>
 * </ul>
 */
public class ServerSocketListener_acceptClient_1_STest {

    /**
     * Minimal concrete {@link Client} implementation used only for the test.
     */
    private static class TestClient extends Client {
        TestClient(String remoteHost, Socket socket) throws IOException {
            super(remoteHost, socket);
        }

        @Override
        public void run() {
            // No‑op – the test does not need any client‑side processing.
        }
    }

    @Test
    public void testAcceptClient() throws Exception {
        // -----------------------------------------------------------------
        // 1. Find a free port and bind a ServerSocket to it.
        // -----------------------------------------------------------------
        int freePort;
        try (ServerSocket ss = new ServerSocket(0)) {
            freePort = ss.getLocalPort();
        }

        // -----------------------------------------------------------------
        // 2. Create a ServerSocket bound to the free port.
        // -----------------------------------------------------------------
        ServerSocket serverSocket = new ServerSocket(freePort);

        // -----------------------------------------------------------------
        // 3. Create a concrete listener that returns a {@link TestClient}
        //    instance for each accepted socket.
        // -----------------------------------------------------------------
        ServerSocketListener<TestClient> listener = new ServerSocketListener<TestClient>(serverSocket) {
            @Override
            protected TestClient createClient(String remoteHost, Socket socket) throws IOException {
                return new TestClient(remoteHost, socket);
            }
        };

        // -----------------------------------------------------------------
        // 4. Connect a client socket from another thread so that the call to
        //    acceptClient() does not block indefinitely.
        // -----------------------------------------------------------------
        Thread clientConnector = new Thread(() -> {
            try (Socket ignored = new Socket("localhost", freePort)) {
                // Keep the socket open a short while to ensure the server
                // side sees it as an active connection.
                Thread.sleep(200);
            } catch (Exception e) {
                // Swallow – any failure will cause the test to fail later.
            }
        });
        clientConnector.start();

        // -----------------------------------------------------------------
        // 5. Invoke the method under test.
        // -----------------------------------------------------------------
        TestClient accepted = listener.acceptClient();

        // -----------------------------------------------------------------
        // 6. Verify the result.
        // -----------------------------------------------------------------
        assertNotNull("acceptClient() should return a non‑null client", accepted);
        assertTrue("Returned client’s socket should be connected", accepted.getSocket().isConnected());

        // -----------------------------------------------------------------
        // 7. Clean‑up resources.
        // -----------------------------------------------------------------
        CloseUtil.closeQuietly(accepted.getSocket());
        CloseUtil.closeQuietly(serverSocket);
        clientConnector.join();
    }
}
