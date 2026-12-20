package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class RemoteReceiverServerListenerTest {

    private ServerSocket serverSocket;
    private RemoteReceiverServerListener listener;

    @Before
    public void setUp() throws IOException {
        // bind to an ephemeral port (0) – the OS will pick a free one
        serverSocket = new ServerSocket(0);
        listener = new RemoteReceiverServerListener(serverSocket);
    }

    @After
    public void tearDown() throws IOException {
        if (listener != null) {
            listener.close();
        }
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
    }

    /**
     * Verify that the public constructor creates a listener instance.
     */
    @Test
    public void testConstructorCreatesListener() {
        assertNotNull("Listener should be instantiated", listener);
    }

    /**
     * The constructor must reject a null ServerSocket.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructorNullServerSocketThrowsNPE() {
        new RemoteReceiverServerListener(null);
    }

    /**
     * The {@code acceptClient()} method should block until a remote socket
     * connects and then return a non‑null {@link RemoteReceiverClient}
     * implementation.
     */
    @Test
    public void testAcceptClientReturnsRemoteReceiverClient() throws Exception {
        final CountDownLatch clientAccepted = new CountDownLatch(1);
        final RemoteReceiverClient[] resultHolder = new RemoteReceiverClient[1];
        final IOException[] exceptionHolder = new IOException[1];

        // Run acceptClient() in a background thread because it blocks.
        Thread acceptThread = new Thread(() -> {
            try {
                RemoteReceiverClient client = listener.acceptClient();
                resultHolder[0] = client;
                clientAccepted.countDown();
            } catch (IOException | InterruptedException e) {
                exceptionHolder[0] = (e instanceof IOException) ? (IOException) e : new IOException(e);
                clientAccepted.countDown();
            }
        });
        acceptThread.start();

        // Give the accept thread a moment to start and block on accept().
        Thread.sleep(100);

        // Connect a client socket to the server socket – this should unblock accept().
        try (Socket clientSocket = new Socket("localhost", serverSocket.getLocalPort())) {
            // nothing to send; just establishing the connection is enough.
        }

        // Wait for acceptThread to finish (max 2 seconds).
        assertTrue("acceptClient should complete within timeout", clientAccepted.await(2, TimeUnit.SECONDS));

        // Verify no exception was thrown.
        assertNull("No IOException should have been thrown", exceptionHolder[0]);

        // Verify we received a client instance.
        assertNotNull("acceptClient must return a non‑null client", resultHolder[0]);
        assertTrue("Returned client must implement RemoteReceiverClient",
                resultHolder[0] instanceof RemoteReceiverClient);
    }

    /**
     * After {@code close()} the underlying {@link ServerSocket} is closed,
     * subsequent calls to {@code acceptClient()} must fail with an {@link IOException}.
     */
    @Test
    public void testClosePreventsFurtherAccepts() throws Exception {
        listener.close();

        try {
            listener.acceptClient();
            fail("acceptClient() should throw IOException after listener is closed");
        } catch (IOException expected) {
            // Expected path – the message can be anything, we only care that the exception type is correct.
        }
    }

    /**
     * Calling {@code close()} more than once must be safe and must not throw.
     */
    @Test
    public void testCloseIdempotent() {
        // First close – should succeed.
        listener.close();

        // Second close – must not throw.
        listener.close();
    }

    /**
     * {@code toString()} should contain the simple class name and the
     * server‑socket's local port (useful for debugging).
     */
    @Test
    public void testToStringContainsClassNameAndPort() {
        String s = listener.toString();
        assertNotNull("toString() must not return null", s);
        assertTrue("toString() should contain class name",
                s.contains(RemoteReceiverServerListener.class.getSimpleName()));
        assertTrue("toString() should contain the server socket port",
                s.contains(String.valueOf(serverSocket.getLocalPort())));
    }
}
