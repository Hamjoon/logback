package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Tests the {@link ServerSocketListener#acceptClient()} method.
 */
public class ServerSocketListener_acceptClient_1_STest {

    @Test
    public void testAcceptClient() throws Exception {
        // -----------------------------------------------------------------
        // 1. Find a free port to bind the ServerSocketListener.
        // -----------------------------------------------------------------
        int freePort;
        try (ServerSocket ss = new ServerSocket(0)) {
            freePort = ss.getLocalPort();
        }

        // -----------------------------------------------------------------
        // 2. Create a concrete listener that simply returns the accepted
        //    Socket as the client object.
        // -----------------------------------------------------------------
        ServerSocketListener<Socket> listener = new ServerSocketListener<Socket>(freePort) {
            @Override
            protected Socket createClient(Socket socket) throws IOException {
                // In this test we just hand the raw socket back.
                return socket;
            }
        };

        // -----------------------------------------------------------------
        // 3. Start the listener – this creates the underlying ServerSocket.
        // -----------------------------------------------------------------
        listener.start();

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
        Socket accepted = listener.acceptClient();

        // -----------------------------------------------------------------
        // 6. Verify the result.
        // -----------------------------------------------------------------
        assertNotNull("acceptClient() should return a non‑null socket", accepted);
        assertTrue("Returned socket should be connected", accepted.isConnected());

        // -----------------------------------------------------------------
        // 7. Clean‑up resources.
        // -----------------------------------------------------------------
        CloseUtil.closeQuietly(accepted);
        listener.stop();
        clientConnector.join();
    }
}
