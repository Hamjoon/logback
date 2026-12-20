package ch.qos.logback.core.net.server;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * JUnit‑4 test suite for {@link RemoteReceiverServerListener}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal client acceptance – a {@link RemoteReceiverClient} instance is created.</li>
 *   <li>Multiple sequential client acceptances.</li>
 *   <li>Behaviour after the listener is closed (accept should fail).</li>
 *   <li>toString() provides a meaningful description.</li>
 *   <li>Idempotent close operation.</li>
 * </ul>
 *
 * No mocking frameworks are used – real {@link ServerSocket} and {@link Socket}
 * objects are created, complying with the requirement to construct real objects
 * through the constructors shown in the supplied API.
 */
public class RemoteReceiverServerListenerTest {

    private ServerSocket serverSocket;
    private RemoteReceiverServerListener listener;

    @Before
    public void setUp() throws IOException {
        // Bind to an arbitrary free port (port 0) – the OS will choose one.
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
     * Verify that {@code acceptClient()} returns a non‑null {@link RemoteReceiverClient}
     * when a socket connects to the underlying {@link ServerSocket}.
     */
    @Test
    public void testAcceptClientCreatesRemoteReceiverClient() throws Exception {
        // Connect a client socket *before* invoking acceptClient – the connection
        // is already pending, so acceptClient should return immediately.
        Socket clientSocket = new Socket("localhost", serverSocket.getLocalPort());

        RemoteReceiverClient client = listener.acceptClient();

        assertNotNull("acceptClient should return a non‑null client", client);
        // The concrete type is RemoteReceiverStreamClient, but we only rely on the
        // public interface.
        assertTrue("Returned client must implement RemoteReceiverClient",
                client instanceof RemoteReceiverClient);

        // The client should have a socket that is connected to the server side.
        // RemoteReceiverStreamClient does not expose the socket, but we can
        // verify that the server side socket is not closed.
        assertFalse("Listener's server socket must stay open after accept",
                serverSocket.isClosed());

        // Clean up the socket we opened for the test.
        clientSocket.close();
    }

    /**
     * Accept several clients sequentially to ensure the listener can be reused.
     */
    @Test
    public void testMultipleSequentialAccepts() throws Exception {
        final int clientCount = 3;
        RemoteReceiverClient[] clients = new RemoteReceiverClient[clientCount];

        for (int i = 0; i < clientCount; i++) {
            Socket socket = new Socket("localhost", serverSocket.getLocalPort());
            clients[i] = listener.acceptClient();
            assertNotNull("Client " + i + " should not be null", clients[i]);
            socket.close(); // close the test socket – the listener keeps its own copy.
        }

        // Simple sanity check: all entries are distinct objects.
        assertNotSame(clients[0], clients[1]);
        assertNotSame(clients[1], clients[2]);
    }

    /**
     * After {@code close()} is called, subsequent calls to {@code acceptClient()}
     * must fail with an {@link IOException}.
     */
    @Test(expected = IOException.class)
    public void testAcceptAfterCloseThrowsIOException() throws Exception {
        listener.close();
        // The listener's internal ServerSocket is closed, so acceptClient should
        // propagate an IOException.
        listener.acceptClient();
    }

    /**
     * Verify that calling {@code close()} more than once does not throw and
     * leaves the listener in a consistent closed state.
     */
    @Test
    public void testIdempotentClose() throws Exception {
        listener.close(); // first close – should succeed
        // second close – must not throw any exception
        listener.close();

        // The underlying ServerSocket must be closed.
        assertTrue("ServerSocket should be closed after close()", serverSocket.isClosed());
    }

    /**
     * The {@code toString()} implementation should contain the class name and
     * the listening port (useful for debugging). This test checks that the
     * class name appears.
     */
    @Test
    public void testToStringContainsClassNameAndPort() {
        String description = listener.toString();
        assertTrue("toString should contain class name",
                description.contains(RemoteReceiverServerListener.class.getSimpleName()));
        assertTrue("toString should contain the listening port",
                description.contains(String.valueOf(serverSocket.getLocalPort())));
    }

    /**
     * Demonstrates that {@code acceptClient()} can be called from a different
     * thread while the client connects later. This mimics a realistic asynchronous
     * server scenario.
     */
    @Test
    public void testAcceptClientWithDelayedConnection() throws Exception {
        final CountDownLatch acceptCalled = new CountDownLatch(1);
        final RemoteReceiverClient[] clientHolder = new RemoteReceiverClient[1];

        Thread acceptThread = new Thread(() -> {
            try {
                acceptCalled.countDown(); // signal that we are about to block
                clientHolder[0] = listener.acceptClient();
            } catch (IOException e) {
                fail("acceptClient threw IOException: " + e.getMessage());
            }
        });
        acceptThread.start();

        // Ensure the accept thread is waiting on acceptClient().
        assertTrue("Accept thread should have called acceptClient()", acceptCalled.await(2, TimeUnit.SECONDS));

        // Now connect the client – this should unblock acceptClient().
        Socket delayedSocket = new Socket("localhost", serverSocket.getLocalPort());
        // Give a little time for the accept to complete.
        acceptThread.join(2000);

        assertNotNull("Client should have been accepted after delayed connection", clientHolder[0]);
        delayedSocket.close();
    }
}
