package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ServerSocketListener;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.lang.reflect.Field;

/**
 * Tests the {@code acceptClient()} method of {@link ServerSocketListener}.
 */
public class ServerSocketListener_acceptClient_1_SDTest {

    @Test
    public void testAcceptClient() throws Exception {
        // ------------------------------------------------------------
        // Arrange: create a real ServerSocket bound to an ephemeral port
        // ------------------------------------------------------------
        ServerSocket serverSocket = new ServerSocket(0); // 0 => any free port

        // Create a concrete listener that simply returns the raw Socket
        ServerSocketListener<Socket> listener = new ServerSocketListener<Socket>() {
            @Override
            protected Socket createClient(Socket socket) {
                // In the real implementation this would wrap the socket,
                // but for the purpose of this test we just return it.
                return socket;
            }
        };

        // Inject the ServerSocket instance via reflection (the field is
        // package‑private / private in the original class).
        Field ssField = ServerSocketListener.class.getDeclaredField("serverSocket");
        ssField.setAccessible(true);
        ssField.set(listener, serverSocket);

        // ------------------------------------------------------------
        // Act: start a client that connects to the server, then call
        //      acceptClient() which should block until the connection
        // ------------------------------------------------------------
        Thread clientThread = new Thread(() -> {
            try (Socket ignored = new Socket("localhost", serverSocket.getLocalPort())) {
                // Keep the socket open a short while so the listener can
                // obtain it before the client thread exits.
                Thread.sleep(200);
            } catch (Exception e) {
                // Ignored – any failure will cause the test to fail later.
            }
        });
        clientThread.start();

        // The method under test – it should return a non‑null, connected socket.
        Socket acceptedSocket = listener.acceptClient();

        // ------------------------------------------------------------
        // Assert: verify the returned socket is usable and matches expectations
        // ------------------------------------------------------------
        assertNotNull("acceptClient() should return a non‑null socket", acceptedSocket);
        assertTrue("Returned socket should be connected", acceptedSocket.isConnected());
        assertFalse("Returned socket should not be closed", acceptedSocket.isClosed());

        // Clean‑up resources
        acceptedSocket.close();
        serverSocket.close();
        clientThread.join();
    }
}
