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
 * JUnit‑4 test suite for {@link ServerSocketListener}.
 *
 * The tests cover:
 * <ul>
 *   <li>String representation of the listener (uses the private {@code socketAddressToString}).</li>
 *   <li>Proper closing of the underlying {@link ServerSocket} via {@code close()}.</li>
 *   <li>Successful acceptance of a client connection, verification that the
 *       {@code createClient} hook receives the correct id and socket, and that the
 *       method returns the value supplied by the hook (here {@code null}).</li>
 *   <li>Propagation of {@link IOException} when {@code acceptClient()} is invoked on a closed
 *       server socket.</li>
 * </ul>
 *
 * No external mocking frameworks are used for the library classes; a concrete
 * test implementation of {@code ServerSocketListener} is supplied that records
 * the parameters passed to {@code createClient}.
 */
public class ServerSocketListenerTest {

    /** Server socket bound to an automatically allocated free port. */
    private ServerSocket serverSocket;

    /** Concrete listener used in the tests. */
    private TestListener listener;

    /** Simple concrete subclass of {@link ServerSocketListener} used for testing. */
    private static class TestListener extends ServerSocketListener<Client> {

        /** Captured identifier passed to {@code createClient}. */
        String capturedId;

        /** Captured socket passed to {@code createClient}. */
        Socket capturedSocket;

        TestListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        @Override
        protected Client createClient(String id, Socket socket) throws IOException {
            // Record the parameters for later verification and return null.
            this.capturedId = id;
            this.capturedSocket = socket;
            return null; // returning null is acceptable for the test.
        }
    }

    /** Helper that converts a {@link SocketAddress} to the same format used by the class under test. */
    private static String addressToString(SocketAddress address) {
        String addr = address.toString();
        int i = addr.indexOf('/');
        if (i >= 0) {
            addr = addr.substring(i + 1);
        }
        return addr;
    }

    @Before
    public void setUp() throws IOException {
        // Bind to port 0 → the OS picks an available port.
        serverSocket = new ServerSocket(0);
        listener = new TestListener(serverSocket);
    }

    @After
    public void tearDown() {
        // Ensure resources are released even if a test fails.
        CloseUtil.closeQuietly(serverSocket);
    }

    /**
     * Verifies that {@code toString()} returns the local address without a leading '/'.
     */
    @Test
    public void testToStringReturnsLocalAddressWithoutSlash() {
        String expected = addressToString(serverSocket.getLocalSocketAddress());
        assertEquals("Listener toString() should match the formatted local address",
                expected, listener.toString());
    }

    /**
     * Ensures that {@code close()} actually closes the underlying {@link ServerSocket}.
     */
    @Test
    public void testCloseClosesServerSocket() {
        assertFalse("ServerSocket should be open before close()", serverSocket.isClosed());
        listener.close();
        assertTrue("ServerSocket must be closed after listener.close()", serverSocket.isClosed());
    }

    /**
     * Tests the full accept flow:
     * <ol>
     *   <li>Establish a client connection from a separate thread.</li>
     *   <li>Invoke {@code acceptClient()} and verify it returns the value supplied by {@code createClient}
     *       (null in this test).</li>
     *   <li>Check that the id and socket passed to {@code createClient} are correctly derived
     *       from the remote socket address.</li>
     * </ol>
     */
    @Test
    public void testAcceptClientReturnsNullAndCapturesIdAndSocket() throws Exception {
        // Start a client that connects to the server socket.
        Thread clientThread = new Thread(() -> {
            try (Socket ignored = new Socket("localhost", serverSocket.getLocalPort())) {
                // The socket is closed automatically by the try‑with‑resources.
                // No further action required – the server side will accept it.
                Thread.sleep(100); // keep the connection alive briefly.
            } catch (Exception e) {
                // If the connection fails the test will time‑out, but we print the stack trace
                // to aid debugging.
                e.printStackTrace();
            }
        });
        clientThread.start();

        // Accept the client on the server side.
        Client result = listener.acceptClient();

        // The test listener returns null, so the result must be null.
        assertNull("acceptClient() should return the value from createClient (null)", result);

        // Verify that the hook received the correct information.
        assertNotNull("createClient should have been invoked with a non‑null id", listener.capturedId);
        assertNotNull("createClient should have been invoked with a non‑null socket", listener.capturedSocket);

        // The expected id is the remote address of the server‑side socket.
        String expectedId = addressToString(listener.capturedSocket.getRemoteSocketAddress());
        assertEquals("Captured id must be the remote address without leading '/'",
                expectedId, listener.capturedId);

        // Clean up.
        clientThread.join();
    }

    /**
     * Confirms that {@code acceptClient()} propagates an {@link IOException}
     * when the underlying {@link ServerSocket} is closed.
     */
    @Test(expected = IOException.class)
    public void testAcceptClientPropagatesIOExceptionWhenClosed() throws IOException, InterruptedException {
        // Close the server socket before calling acceptClient().
        listener.close();
        // This call must throw IOException because the socket is already closed.
        listener.acceptClient();
    }
}
