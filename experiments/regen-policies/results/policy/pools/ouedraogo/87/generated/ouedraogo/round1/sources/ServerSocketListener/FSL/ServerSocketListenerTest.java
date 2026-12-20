package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketAddress;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

public class ServerSocketListenerTest {

    private ServerSocket serverSocket;
    private TestListener listener;

    /** Simple concrete implementation of {@link Client} used for the tests. */
    private static class TestClient implements Client {
        final String id;
        final Socket socket;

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

        @Override
        public void close() throws IOException {
            // close the underlying socket quietly – the test framework will clean up.
            CloseUtil.closeQuietly(socket);
        }
    }

    /** Concrete subclass of the abstract {@link ServerSocketListener}. */
    private static class TestListener extends ServerSocketListener<TestClient> {
        TestListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        @Override
        protected TestClient createClient(String id, Socket socket) throws IOException {
            // The test client simply records the id and socket for verification.
            return new TestClient(id, socket);
        }
    }

    @Before
    public void setUp() throws IOException {
        // Bind to an ephemeral port (port 0) so the test does not interfere with other processes.
        serverSocket = new ServerSocket(0);
        listener = new TestListener(serverSocket);
    }

    @After
    public void tearDown() {
        // Ensure everything is closed even if a test fails.
        listener.close();
        CloseUtil.closeQuietly(serverSocket);
    }

    /**
     * Verifies that {@link ServerSocketListener#acceptClient()} returns a client whose id
     * matches the remote socket address (with the leading '/' stripped) and that the
     * underlying socket is the one accepted by the server socket.
     */
    @Test
    public void testAcceptClientReturnsCorrectIdAndSocket() throws Exception {
        final CountDownLatch latch = new CountDownLatch(1);
        final AtomicReference<TestClient> clientRef = new AtomicReference<>();

        // Start a thread that blocks on acceptClient().
        Thread acceptThread = new Thread(() -> {
            try {
                TestClient client = listener.acceptClient();
                clientRef.set(client);
            } catch (IOException e) {
                // Propagate to the test thread via the latch (failure case).
                throw new RuntimeException(e);
            } finally {
                latch.countDown();
            }
        });
        acceptThread.start();

        // Give the accept thread a moment to start and block on accept().
        assertTrue("Accept thread did not start in time",
                latch.await(100, TimeUnit.MILLISECONDS) == false);

        // Connect a normal client socket to the server socket.
        Socket clientSocket = new Socket("127.0.0.1", serverSocket.getLocalPort());

        // Wait for the accept thread to finish (max 2 seconds).
        assertTrue("acceptClient did not return in time", latch.await(2, TimeUnit.SECONDS));

        // Verify the returned TestClient.
        TestClient acceptedClient = clientRef.get();
        assertNotNull("Accepted client should not be null", acceptedClient);
        assertSame("The socket returned by the listener must be the same as the accepted socket",
                clientSocket, acceptedClient.getSocket());

        // Build the expected id string – remote address of the client socket without the leading '/'.
        SocketAddress remoteAddr = clientSocket.getRemoteSocketAddress();
        String expectedId = remoteAddr.toString();
        int slashIdx = expectedId.indexOf('/');
        if (slashIdx >= 0) {
            expectedId = expectedId.substring(slashIdx + 1);
        }

        assertEquals("Client id must be derived from remote socket address",
                expectedId, acceptedClient.getId());

        // Clean up the client socket created by the test (the server side socket is closed by the listener).
        CloseUtil.closeQuietly(clientSocket);
    }

    /**
     * Verifies that {@link ServerSocketListener#acceptClient()} throws an {@link IOException}
     * when the underlying {@link ServerSocket} is closed before the call.
     */
    @Test(expected = IOException.class)
    public void testAcceptClientThrowsWhenServerSocketClosed() throws IOException {
        // Close the server socket first.
        listener.close();

        // This call must fail immediately with an IOException.
        listener.acceptClient();
    }

    /**
     * Checks that {@link ServerSocketListener#close()} closes the underlying {@link ServerSocket}
     * quietly (i.e., without throwing) and that subsequent calls to {@code isClosed()} return true.
     */
    @Test
    public void testCloseClosesUnderlyingServerSocket() {
        assertFalse("Server socket should be open before close()", serverSocket.isClosed());

        listener.close();

        assertTrue("Server socket must be closed after listener.close()", serverSocket.isClosed());
    }

    /**
     * Validates the {@link ServerSocketListener#toString()} implementation.
     * It must return the local socket address without the leading '/'.
     */
    @Test
    public void testToStringReturnsLocalAddressWithoutSlash() {
        String toStringResult = listener.toString();

        SocketAddress localAddr = serverSocket.getLocalSocketAddress();
        String expected = localAddr.toString();
        int slashIdx = expected.indexOf('/');
        if (slashIdx >= 0) {
            expected = expected.substring(slashIdx + 1);
        }

        assertEquals("toString() must return the formatted local address", expected, toStringResult);
    }

    /**
     * Additional sanity test for the private {@code socketAddressToString} helper.
     * We invoke it indirectly via {@code toString()} with a mocked address that
     * contains no '/' character to ensure the method returns the original string.
     *
     * Note: because the helper is private we cannot call it directly; instead we
     * create a dummy {@link ServerSocket} whose {@code getLocalSocketAddress()}
     * returns a custom {@link SocketAddress} implementation.
     */
    @Test
    public void testSocketAddressToStringHandlesAddressWithoutSlash() throws Exception {
        // Custom SocketAddress that returns a string without a slash.
        SocketAddress fakeAddress = new SocketAddress() {
            @Override
            public String toString() {
                return "myhost:12345";
            }
        };

        // Using reflection to set the serverSocket field to a dummy ServerSocket whose
        // getLocalSocketAddress() returns the fake address.
        ServerSocket dummyServerSocket = new ServerSocket(0) {
            @Override
            public SocketAddress getLocalSocketAddress() {
                return fakeAddress;
            }
        };

        TestListener dummyListener = new TestListener(dummyServerSocket);
        String result = dummyListener.toString();

        assertEquals("socketAddressToString should return the original string when no '/' is present",
                "myhost:12345", result);

        // Clean up.
        dummyListener.close();
    }
}
