package ch.qos.logback.core.net.server;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link RemoteReceiverServerListener}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Construction with a valid {@link ServerSocket}</li>
 *   <li>Construction with {@code null} (expected NPE)</li>
 *   <li>Behaviour of {@link RemoteReceiverServerListener#close()}</li>
 *   <li>Non‑null, informative {@link RemoteReceiverServerListener#toString()}</li>
 *   <li>Accepting a client when the underlying {@link ServerSocket} is closed
 *       (expected {@link IOException})</li>
 * </ul>
 *
 * <p>Only public API defined in the supplied class hierarchy is used; no mocking
 * or subclassing of library types is performed, in accordance with the
 * requirements.</p>
 */
public class RemoteReceiverServerListenerTest {

    /** A server socket that will be used for the majority of the tests. */
    private ServerSocket serverSocket;

    /** The listener under test. */
    private RemoteReceiverServerListener listener;

    @Before
    public void setUp() throws IOException {
        // Bind to an arbitrary free port (port 0 lets the OS choose)
        serverSocket = new ServerSocket(0);
        listener = new RemoteReceiverServerListener(serverSocket);
    }

    @After
    public void tearDown() throws IOException {
        // Ensure resources are released even if a test fails.
        if (listener != null) {
            listener.close();
        }
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
    }

    /**
     * Verify that the listener can be constructed with a non‑null {@link ServerSocket}
     * and that the internal state is consistent (i.e. {@code toString()} does not
     * throw and returns a non‑empty string).
     */
    @Test
    public void testConstructorWithValidSocket() {
        assertNotNull("Listener should be instantiated", listener);
        String description = listener.toString();
        assertNotNull("toString() must not return null", description);
        assertFalse("toString() should contain some information", description.trim().isEmpty());
    }

    /**
     * The {@link RemoteReceiverServerListener} constructor delegates to the
     * superclass which expects a non‑null {@link ServerSocket}. Supplying {@code null}
     * must result in a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullSocketThrows() {
        new RemoteReceiverServerListener(null);
    }

    /**
     * Closing the listener should close the underlying {@link ServerSocket}
     * without throwing an exception. Subsequent calls to {@code close()} must be
     * idempotent.
     */
    @Test
    public void testCloseIsIdempotentAndClosesUnderlyingSocket() throws IOException {
        assertFalse("ServerSocket should be open before close()", serverSocket.isClosed());

        listener.close();

        assertTrue("ServerSocket must be closed after listener.close()", serverSocket.isClosed());

        // Second close must not raise any exception.
        listener.close();
        assertTrue("ServerSocket must remain closed after second close()", serverSocket.isClosed());
    }

    /**
     * {@code toString()} should never return {@code null} and should contain the
     * simple class name for easier debugging.
     */
    @Test
    public void testToStringContainsClassName() {
        String s = listener.toString();
        assertNotNull("toString() must not be null", s);
        assertTrue("toString() should contain class name",
                s.contains(RemoteReceiverServerListener.class.getSimpleName()));
    }

    /**
     * When the underlying {@link ServerSocket} is closed, {@link ServerSocketListener#acceptClient()}
     * must propagate an {@link IOException}. This verifies proper error handling for the
     * edge case where the server socket becomes unavailable while waiting for a client.
     */
    @Test(expected = IOException.class)
    public void testAcceptClientThrowsWhenServerSocketClosed() throws IOException, InterruptedException {
        // Close the server socket to force an error condition.
        listener.close();

        // The call should immediately fail with IOException because the socket is closed.
        listener.acceptClient();
    }

    /**
     * Additional sanity check: when a client connects, {@code acceptClient()} should
     * return a non‑null {@link RemoteReceiverClient} instance. The test creates a
     * real TCP connection to the listening server socket.
     *
     * <p>Note: This test does not inspect the concrete implementation of the returned
     * client (which is {@code RemoteReceiverStreamClient}) because that class is not
     * part of the provided source. The contract we can verify is that the returned
     * object implements {@link RemoteReceiverClient} and is not {@code null}.</p>
     */
    @Test
    public void testAcceptClientReturnsRemoteReceiverClient() throws IOException, InterruptedException {
        // Start a background thread that will connect to the server socket.
        Thread connector = new Thread(() -> {
            try (Socket s = new Socket("localhost", serverSocket.getLocalPort())) {
                // No data exchange is needed; the mere connection is sufficient.
            } catch (IOException ignored) {
            }
        });
        connector.start();

        // acceptClient() should block until the connector thread establishes the connection.
        RemoteReceiverClient client = listener.acceptClient();

        assertNotNull("acceptClient should return a client instance", client);
        // Verify that the returned object implements the expected interface.
        assertTrue("Returned client must implement RemoteReceiverClient",
                client instanceof RemoteReceiverClient);
    }
}
