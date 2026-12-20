package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverServerListener;
import ch.qos.logback.core.net.server.RemoteReceiverClient;
import ch.qos.logback.core.net.server.ServerListener;
import org.junit.Test;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class RemoteReceiverServerListenerTest {

    /**
     * Verify that {@code acceptClient()} blocks until a remote socket connects,
     * creates a {@link RemoteReceiverClient} instance and returns it.
     */
    @Test
    public void testAcceptClientCreatesRemoteReceiverClient() throws Exception {
        // Use an OS‑assigned free port.
        try (ServerSocket serverSocket = new ServerSocket(0);
             RemoteReceiverServerListener listener = new RemoteReceiverServerListener(serverSocket)) {

            final int port = serverSocket.getLocalPort();
            final CountDownLatch clientConnected = new CountDownLatch(1);

            // Start a background thread that connects to the server socket.
            Thread connector = new Thread(() -> {
                try (Socket socket = new Socket("localhost", port)) {
                    // signal that the connection has been made
                    clientConnected.countDown();
                    // keep the socket open long enough for the listener to accept it
                    Thread.sleep(200);
                } catch (Exception ignored) {
                }
            });
            connector.start();

            // Wait until the connector thread has opened the socket (or timeout).
            assertTrue("Connector thread did not open socket in time",
                    clientConnected.await(2, TimeUnit.SECONDS));

            // acceptClient() should now return a non‑null RemoteReceiverClient.
            RemoteReceiverClient client = listener.acceptClient();
            assertNotNull("acceptClient() returned null", client);
            assertTrue("Returned client does not implement RemoteReceiverClient",
                    client instanceof RemoteReceiverClient);

            // The concrete implementation class is expected to be RemoteReceiverStreamClient.
            String className = client.getClass().getSimpleName();
            assertEquals("RemoteReceiverStreamClient", className);
        }
    }

    /**
     * Verify that {@code close()} shuts down the underlying {@link ServerSocket}
     * and that subsequent calls to {@code acceptClient()} fail with an {@link IOException}.
     */
    @Test
    public void testClosePreventsFurtherAccepts() throws Exception {
        ServerSocket serverSocket = new ServerSocket(0);
        RemoteReceiverServerListener listener = new RemoteReceiverServerListener(serverSocket);
        listener.close();

        // After closing, attempts to accept a client must throw IOException.
        try {
            listener.acceptClient();
            fail("Expected IOException after listener has been closed");
        } catch (IOException expected) {
            // Expected path
        } finally {
            // Ensure resources are released even if the test fails.
            listener.close();
        }
    }

    /**
     * Verify that constructing the listener with a {@code null} {@link ServerSocket}
     * results in a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructorRejectsNullServerSocket() {
        new RemoteReceiverServerListener(null);
    }

    /**
     * Verify that {@code toString()} returns a non‑null, non‑empty string that
     * contains the class name. This is a lightweight sanity check for the
     * inherited implementation.
     */
    @Test
    public void testToStringProvidesMeaningfulInfo() throws IOException {
        try (ServerSocket ss = new ServerSocket(0);
             RemoteReceiverServerListener listener = new RemoteReceiverServerListener(ss)) {

            String description = listener.toString();
            assertNotNull("toString() returned null", description);
            assertFalse("toString() returned an empty string", description.trim().isEmpty());
            assertTrue("toString() should contain class name",
                    description.contains(RemoteReceiverServerListener.class.getSimpleName()));
        }
    }
}
