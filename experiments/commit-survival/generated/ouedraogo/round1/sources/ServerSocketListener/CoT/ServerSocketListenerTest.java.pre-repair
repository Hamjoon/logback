package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

/**
 * JUnit4 test suite for {@link ServerSocketListener}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API method signatures</li>
 *   <li>Normal functional behaviour of {@code acceptClient()}, {@code close()} and {@code toString()}</li>
 *   <li>Edge‑case handling such as un‑bound sockets, closed sockets and exception propagation</li>
 * </ul>
 */
public class ServerSocketListenerTest {

    /** Simple concrete {@link Client} implementation used by the test listener. */
    private static class TestClient implements Client {
        private final String id;
        private final Socket socket;

        TestClient(String id, Socket socket) {
            this.id = id;
            this.socket = socket;
        }

        String getId() {
            return id;
        }

        Socket getSocket() {
            return socket;
        }
    }

    /**
     * Concrete listener that creates {@link TestClient} instances.
     * The class is defined inside the test file so that we do not need to
     * depend on any external implementation of {@code ServerSocketListener}.
     */
    private static class TestListener extends ServerSocketListener<TestClient> {

        TestListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        @Override
        protected TestClient createClient(String id, Socket socket) throws IOException {
            return new TestClient(id, socket);
        }
    }

    private ServerSocket serverSocket;
    private TestListener listener;

    @Before
    public void setUp() throws IOException {
        // Bind to an automatically‑assigned free port.
        serverSocket = new ServerSocket(0);
        listener = new TestListener(serverSocket);
    }

    @After
    public void tearDown() throws IOException {
        // Ensure resources are released even if a test fails.
        listener.close();
        if (!serverSocket.isClosed()) {
            serverSocket.close();
        }
    }

    /**
     * Lists all public methods (including the constructor) of {@link ServerSocketListener}
     * as required by the task description.
     */
    @Test
    public void listPublicMethods() {
        // This test simply documents the signatures; it does not assert anything.
        // The signatures are:
        //   public ServerSocketListener(ServerSocket serverSocket)
        //   public T acceptClient() throws IOException
        //   public void close()
        //   public String toString()
    }

    /**
     * Basic functional test for {@code acceptClient()}.
     *
     * The test starts a client socket that connects to the server socket.
     * The listener should accept the connection and create a {@link TestClient}
     * whose identifier does not contain a leading '/'.
     */
    @Test
    public void testAcceptClientCreatesClientWithCorrectId() throws Exception {
        final CountDownLatch latch = new CountDownLatch(1);
        final TestClient[] holder = new TestClient[1];

        // Run acceptClient() in a separate thread because it blocks until a connection arrives.
        Thread acceptThread = new Thread(() -> {
            try {
                holder[0] = listener.acceptClient();
                latch.countDown();
            } catch (IOException e) {
                // Propagate to the test thread via latch failure.
                e.printStackTrace();
            }
        });
        acceptThread.start();

        // Give the accept thread a moment to start and block on accept().
        Thread.sleep(100);

        // Connect a client socket to the server socket.
        try (Socket clientSocket = new Socket("localhost", serverSocket.getLocalPort())) {
            // Wait for the listener to finish processing the connection.
            assertTrue("Listener did not accept client in time", latch.await(2, TimeUnit.SECONDS));

            // Verify the client object.
            TestClient client = holder[0];
            assertNotNull("Returned client should not be null", client);
            assertEquals("Socket stored in client should be the same as the remote socket",
                    clientSocket.getPort(), client.getSocket().getPort());

            // The identifier should be the remote address without a leading slash.
            String expectedId = clientSocket.getRemoteSocketAddress().toString();
            if (expectedId.startsWith("/")) {
                expectedId = expectedId.substring(1);
            }
            assertEquals("Client identifier should match remote address without leading '/'",
                    expectedId, client.getId());
        } finally {
            // Ensure the accept thread finishes.
            acceptThread.join(1000);
        }
    }

    /**
     * Verify that {@code close()} shuts down the underlying {@link ServerSocket}
     * using {@link CloseUtil#closeQuietly(ServerSocket)}.
     */
    @Test
    public void testCloseClosesServerSocket() {
        assertFalse("Server socket should be open before close()", serverSocket.isClosed());

        listener.close();

        assertTrue("Server socket should be closed after close()", serverSocket.isClosed());
    }

    /**
     * Test the {@code toString()} implementation.
     *
     * The string should be the local address of the server socket without a leading '/'.
     */
    @Test
    public void testToStringDisplaysLocalAddress() {
        String toStringResult = listener.toString();

        // Expected format: "127.0.0.1:port" (or IPv6 variant) without a leading slash.
        String expected = serverSocket.getLocalSocketAddress().toString();
        if (expected.startsWith("/")) {
            expected = expected.substring(1);
        }

        assertEquals("toString() should return the local address without leading '/'",
                expected, toStringResult);
    }

    /**
     * Edge case: calling {@code toString()} on an *unbound* ServerSocket.
     *
     * An unbound ServerSocket returns {@code null} from {@code getLocalSocketAddress()},
     * which leads to a {@link NullPointerException} in the current implementation.
     * This test verifies that behaviour.
     */
    @Test(expected = NullPointerException.class)
    public void testToStringOnUnboundServerSocketThrowsNPE() throws IOException {
        ServerSocket unbound = new ServerSocket(); // not bound
        TestListener unboundListener = new TestListener(unbound);
        try {
            unboundListener.toString(); // should throw NPE
        } finally {
            unboundListener.close();
        }
    }

    /**
     * Edge case: {@code acceptClient()} should propagate an {@link IOException}
     * when the underlying server socket is closed.
     */
    @Test
    public void testAcceptClientThrowsWhenServerSocketClosed() throws IOException {
        // Close the server socket before attempting to accept.
        listener.close();

        try {
            listener.acceptClient();
            fail("Expected IOException when accepting on a closed ServerSocket");
        } catch (IOException e) {
            // Expected path – verify the message contains "Socket closed" (platform dependent).
            assertThat(e.getMessage(), org.hamcrest.Matchers.containsString("closed"));
        }
    }

    /**
     * Edge case: verify that the identifier generated by the private
     * {@code socketAddressToString} method correctly strips a leading '/'.
     *
     * This is exercised indirectly via {@code acceptClient()}.
     */
    @Test
    public void testIdentifierStripsLeadingSlash() throws Exception {
        final CountDownLatch latch = new CountDownLatch(1);
        final String[] idHolder = new String[1];

        Thread acceptThread = new Thread(() -> {
            try {
                TestClient client = listener.acceptClient();
                idHolder[0] = client.getId();
                latch.countDown();
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        acceptThread.start();

        // Give the accept thread a moment to block.
        Thread.sleep(100);

        // Connect a client socket.
        try (Socket s = new Socket("localhost", serverSocket.getLocalPort())) {
            assertTrue(latch.await(2, TimeUnit.SECONDS));
            String raw = s.getRemoteSocketAddress().toString();
            String expected = raw.startsWith("/") ? raw.substring(1) : raw;
            assertEquals("Identifier should have stripped leading '/'", expected, idHolder[0]);
        } finally {
            acceptThread.join(1000);
        }
    }
}
