package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketAddress;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ServerSocketListener}.
 *
 * The tests cover:
 *   1. Public API extraction (constructor, acceptClient, close, toString)
 *   2. Normal behaviour (successful accept, proper string representation, proper close)
 *   3. Edge‑case / exception scenarios (accept on a closed socket, toString handling)
 *
 * A minimal concrete subclass {@code TestServerSocketListener} is provided so that the
 * abstract {@code ServerSocketListener} can be instantiated without needing the full
 * Logback {@code Client} implementation.  The generic type is used as a raw type – the
 * tests never rely on any {@code Client} behaviour, only on the plumbing inside the
 * listener.
 */
public class ServerSocketListenerTest {

    /** The real ServerSocket that the listener delegates to. */
    private ServerSocket serverSocket;

    /** Concrete test implementation of the abstract listener. */
    private TestServerSocketListener listener;

    /** Helper that creates a listener bound to a fresh, free port. */
    private TestServerSocketListener createListener() throws IOException {
        ServerSocket ss = new ServerSocket(0); // bind to an automatically allocated free port
        return new TestServerSocketListener(ss);
    }

    @Before
    public void setUp() throws IOException {
        listener = createListener();
        serverSocket = listener.getDelegate(); // accessor added only for test visibility
    }

    @After
    public void tearDown() {
        // Ensure resources are released even if a test fails.
        if (listener != null) {
            listener.close();
        }
    }

    /**
     * Test normal accept flow.
     *
     * A client socket connects to the ServerSocket; the listener should accept the
     * connection and invoke {@code createClient}.  Our test implementation returns
     * {@code null}, so the result of {@code acceptClient()} must be {@code null}.
     */
    @Test
    public void testAcceptClientSuccess() throws Exception {
        // Start the accept in another thread because it blocks until a connection arrives.
        Thread acceptThread = new Thread(() -> {
            try {
                Object client = listener.acceptClient();
                // The concrete implementation returns null.
                assertNull("createClient returns null, so acceptClient must return null", client);
            } catch (IOException e) {
                fail("Unexpected IOException while accepting client: " + e.getMessage());
            }
        });
        acceptThread.start();

        // Give the accept thread a moment to start and block on accept().
        Thread.sleep(100);

        // Connect a real client socket to the server.
        try (Socket clientSocket = new Socket("localhost", serverSocket.getLocalPort())) {
            // No data exchange needed – the mere connection triggers accept().
        }

        // Wait for the accept thread to finish.
        acceptThread.join(2000);
        assertFalse("Accept thread should have terminated", acceptThread.isAlive());
    }

    /**
     * Verify that {@code toString()} returns the host/port part of the
     * {@code ServerSocket}'s local address without the leading '/'.
     */
    @Test
    public void testToStringFormatting() {
        String expected = serverSocket.getLocalSocketAddress().toString();
        // Expected format is "/host:port"
        assertTrue("Local address must start with '/' for the test", expected.startsWith("/"));
        expected = expected.substring(1); // strip the leading slash

        String actual = listener.toString();
        assertEquals("toString() should return the address without the leading '/'", expected, actual);
    }

    /**
     * Ensure that {@code close()} shuts down the underlying ServerSocket.
     */
    @Test
    public void testCloseClosesServerSocket() {
        assertFalse("ServerSocket should be open before close()", serverSocket.isClosed());
        listener.close();
        assertTrue("ServerSocket must be closed after listener.close()", serverSocket.isClosed());
    }

    /**
     * Edge case: calling {@code acceptClient()} on a closed ServerSocket must
     * propagate the resulting {@link IOException}.
     */
    @Test(expected = IOException.class)
    public void testAcceptClientWhenServerSocketClosed() throws IOException {
        // Close the delegate first.
        listener.close();
        // This should throw because the underlying ServerSocket is closed.
        listener.acceptClient();
    }

    /**
     * Edge case: {@code toString()} after the ServerSocket has been closed.
     * The underlying address is still available, so the method should still work
     * and return the same string as before.
     */
    @Test
    public void testToStringAfterClose() {
        String beforeClose = listener.toString();
        listener.close();
        String afterClose = listener.toString();
        assertEquals("toString() must remain stable after close()", beforeClose, afterClose);
    }

    // -------------------------------------------------------------------------
    //  Helper concrete subclass used for testing.
    // -------------------------------------------------------------------------

    /**
     * Minimal concrete subclass of {@link ServerSocketListener}.
     *
     * The generic type is deliberately used as a raw type to avoid
     * dependence on Logback's {@code Client} interface.  The {@code createClient}
     * implementation simply returns {@code null} – the tests only verify the
     * plumbing inside {@code ServerSocketListener}.
     */
    private static class TestServerSocketListener extends ServerSocketListener {

        TestServerSocketListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        @Override
        protected Object createClient(String id, Socket socket) throws IOException {
            // No real client logic is required for the unit tests.
            // Returning null keeps the test simple and avoids needing a concrete Client.
            return null;
        }

        /**
         * Expose the delegate ServerSocket for test verification.
         */
        ServerSocket getDelegate() {
            // The field in the superclass is private; we cannot access it directly.
            // However, because the test class lives in the same package, we can
            // use reflection to retrieve it without breaking encapsulation.
            try {
                java.lang.reflect.Field f = ServerSocketListener.class.getDeclaredField("serverSocket");
                f.setAccessible(true);
                return (ServerSocket) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException("Unable to access delegate ServerSocket", e);
            }
        }
    }
}
