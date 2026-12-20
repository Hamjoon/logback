package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.junit.After;
import org.junit.Before;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketAddress;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ServerSocketListenerTest {

    /** Simple concrete {@link Client} implementation used only for the tests. */
    private static class DummyClient implements Client {
        private final String id;
        private final Socket socket;

        DummyClient(String id, Socket socket) {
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

    /** Concrete subclass of the abstract {@link ServerSocketListener}. */
    private static class TestListener extends ServerSocketListener<DummyClient> {

        private String capturedId;
        private Socket capturedSocket;

        TestListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        @Override
        protected DummyClient createClient(String id, Socket socket) throws IOException {
            // capture the parameters for verification and return a dummy client
            this.capturedId = id;
            this.capturedSocket = socket;
            return new DummyClient(id, socket);
        }

        String getCapturedId() {
            return capturedId;
        }

        Socket getCapturedSocket() {
            return capturedSocket;
        }
    }

    private ServerSocket serverSocket;
    private TestListener listener;

    @Before
    public void setUp() throws IOException {
        // bind to an ephemeral port on the loop‑back interface
        serverSocket = new ServerSocket(0, 1, InetAddress.getLoopbackAddress());
        listener = new TestListener(serverSocket);
    }

    @After
    public void tearDown() throws IOException {
        if (listener != null) {
            listener.close();
        }
    }

    /**
     * Verifies that {@link ServerSocketListener#acceptClient()} returns a client whose
     * identifier is derived from the remote socket address (the part after the leading '/')
     * and that the original {@link Socket} instance is passed through unchanged.
     */
    @Test
    public void testAcceptClientCreatesClientWithCorrectIdAndSocket() throws Exception {
        final CountDownLatch latch = new CountDownLatch(1);
        final DummyClient[] clientHolder = new DummyClient[1];

        // Run acceptClient() in a separate thread because it blocks until a connection arrives.
        Thread acceptThread = new Thread(() -> {
            try {
                clientHolder[0] = listener.acceptClient();
                latch.countDown();
            } catch (IOException e) {
                // Let the test fail if an unexpected exception occurs.
                throw new RuntimeException(e);
            }
        });
        acceptThread.start();

        // Give the accept thread a moment to start and block on accept().
        assertTrue("accept thread did not start in time", latch.await(100, TimeUnit.MILLISECONDS) == false);

        // Connect a client socket to the server socket.
        try (Socket clientSocket = new Socket(InetAddress.getLoopbackAddress(), serverSocket.getLocalPort())) {
            // Wait for the accept thread to finish.
            assertTrue("accept thread timed out", latch.await(2, TimeUnit.SECONDS));
        }

        // Verify the returned client and the captured parameters.
        DummyClient client = clientHolder[0];
        assertNotNull("client must not be null", client);
        assertEquals("captured id must match listener's captured id", listener.getCapturedId(), client.getId());
        assertSame("captured socket must be the same instance used to create the client",
                listener.getCapturedSocket(), client.getSocket());

        // Expected id is the remote address string without the leading '/'.
        String expectedId = client.getSocket().getRemoteSocketAddress().toString();
        int slash = expectedId.indexOf('/');
        if (slash >= 0) {
            expectedId = expectedId.substring(slash + 1);
        }
        assertEquals("client id must be derived from remote socket address", expectedId, client.getId());
    }

    /**
     * Tests that {@link ServerSocketListener#toString()} returns the local socket address
     * without the leading '/' character.
     */
    @Test
    public void testToStringReturnsLocalAddressWithoutSlash() {
        String toStringResult = listener.toString();
        String expected = serverSocket.getLocalSocketAddress().toString();
        int slash = expected.indexOf('/');
        if (slash >= 0) {
            expected = expected.substring(slash + 1);
        }
        assertEquals("toString() must strip the leading '/' from the address", expected, toStringResult);
    }

    /**
     * Ensures that {@link ServerSocketListener#close()} delegates to {@link CloseUtil#closeQuietly(ServerSocket)}.
     * The easiest observable effect is that the underlying {@link ServerSocket} becomes closed.
     */
    @Test
    public void testCloseClosesServerSocket() {
        assertFalse("pre‑condition: server socket must be open", serverSocket.isClosed());
        listener.close();
        assertTrue("server socket must be closed after listener.close()", serverSocket.isClosed());
    }

    /**
     * Directly exercises the private {@code socketAddressToString} method via reflection
     * to verify its handling of addresses that contain or do not contain a '/' character.
     */
    @Test
    public void testSocketAddressToStringBehaviour() throws Exception {
        Method m = ServerSocketListener.class.getDeclaredMethod("socketAddressToString", SocketAddress.class);
        m.setAccessible(true);

        // Address that contains a slash.
        SocketAddress withSlash = new SocketAddress() {
            @Override public String toString() {
                return "/myhost.example.com:9999";
            }
        };
        String resultWithSlash = (String) m.invoke(listener, withSlash);
        assertEquals("myhost.example.com:9999", resultWithSlash);

        // Address that does NOT contain a slash.
        SocketAddress withoutSlash = new SocketAddress() {
            @Override public String toString() {
                return "plainHost:1234";
            }
        };
        String resultWithoutSlash = (String) m.invoke(listener, withoutSlash);
        assertEquals("plainHost:1234", resultWithoutSlash);
    }

    /**
     * Verifies that an {@link IOException} thrown by the underlying {@link ServerSocket}
     * propagates out of {@link ServerSocketListener#acceptClient()} unchanged.
     */
    @Test(expected = IOException.class)
    public void testAcceptClientPropagatesIOException() throws Exception {
        // Use Mockito to create a mock ServerSocket that throws on accept().
        ServerSocket mockServerSocket = org.mockito.Mockito.mock(ServerSocket.class);
        org.mockito.Mockito.when(mockServerSocket.accept()).thenThrow(new IOException("simulated failure"));

        // The listener under test.
        ServerSocketListener<Client> mockListener = new ServerSocketListener<Client>(mockServerSocket) {
            @Override
            protected Client createClient(String id, Socket socket) {
                // This method will never be called because accept() throws.
                return null;
            }
        };

        // This call must throw the configured IOException.
        mockListener.acceptClient();
    }
}
