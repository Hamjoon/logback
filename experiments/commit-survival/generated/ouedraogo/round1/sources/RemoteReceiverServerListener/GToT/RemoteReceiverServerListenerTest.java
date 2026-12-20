package ch.qos.logback.core.net.server;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.io.Serializable;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link RemoteReceiverServerListener}.
 *
 * The suite covers:
 *   • basic construction,
 *   • normal client acceptance,
 *   • behaviour after the listener is closed,
 *   • {@code toString()} contract,
 *   • the protected {@code createClient} factory method (exposed via a test subclass),
 *   • edge‑cases such as a {@code null} {@link ServerSocket} and a closed socket.
 *
 * No external mocking frameworks are used – only real sockets and the
 * concrete classes supplied by the library.
 */
public class RemoteReceiverServerListenerTest {

    private ServerSocket serverSocket;
    private RemoteReceiverServerListener listener;

    @Before
    public void setUp() throws IOException {
        // bind to an arbitrary free port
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
     * Verify that the constructor accepts a non‑null {@link ServerSocket}
     * and stores it.
     */
    @Test
    public void testConstructorCreatesListener() {
        assertNotNull("Listener should be created", listener);
    }

    /**
     * Normal flow – a remote client connects, {@code acceptClient()} should
     * return a non‑null {@link RemoteReceiverClient}.
     */
    @Test
    public void testAcceptClientCreatesRemoteReceiverClient() throws Exception {
        // start a client that connects to the server socket
        Thread clientThread = new Thread(() -> {
            try (Socket socket = new Socket("localhost", serverSocket.getLocalPort())) {
                // keep the socket open long enough for acceptClient() to run
                Thread.sleep(200);
            } catch (Exception ignored) {
            }
        });
        clientThread.start();

        RemoteReceiverClient client = listener.acceptClient();
        assertNotNull("acceptClient() should return a client instance", client);
        // the returned object must implement RemoteReceiverClient
        assertTrue("Returned object must be a RemoteReceiverClient",
                client instanceof RemoteReceiverClient);

        // clean up the client thread
        clientThread.join();
    }

    /**
     * After the listener is closed, subsequent calls to {@code acceptClient()}
     * must fail with an {@link IOException}.
     */
    @Test(expected = IOException.class)
    public void testAcceptClientAfterCloseThrowsIOException() throws Exception {
        listener.close();
        // any call after close should throw IOException
        listener.acceptClient();
    }

    /**
     * {@code toString()} must never return {@code null}. The exact format is
     * not part of the contract, but a non‑empty string is expected.
     */
    @Test
    public void testToStringNotNullOrEmpty() {
        String s = listener.toString();
        assertNotNull("toString() must not return null", s);
        assertFalse("toString() must not return an empty string", s.trim().isEmpty());
    }

    /**
     * The protected {@code createClient} factory method is exercised through
     * a dedicated test subclass that exposes it publicly.
     */
    @Test
    public void testCreateClientViaSubclass() throws Exception {
        // a temporary server socket just to obtain a connected socket pair
        try (ServerSocket tempServer = new ServerSocket(0);
             Socket clientSide = new Socket("localhost", tempServer.getLocalPort())) {

            Socket serverSide = tempServer.accept();

            TestableRemoteReceiverServerListener testableListener =
                    new TestableRemoteReceiverServerListener(serverSocket);

            RemoteReceiverClient created = testableListener.publicCreateClient("test-id", serverSide);
            assertNotNull("createClient should produce a non‑null client", created);
            assertTrue(created instanceof RemoteReceiverClient);
        }
    }

    /**
     * If the supplied {@link Socket} is already closed, {@code createClient}
     * must propagate the resulting {@link IOException}.
     */
    @Test(expected = IOException.class)
    public void testCreateClientWithClosedSocketThrowsIOException() throws Exception {
        Socket closedSocket = new Socket();
        closedSocket.close(); // ensure the socket is closed

        TestableRemoteReceiverServerListener testableListener =
                new TestableRemoteReceiverServerListener(serverSocket);

        // this should throw IOException because the socket cannot be used
        testableListener.publicCreateClient("id", closedSocket);
    }

    /**
     * Passing {@code null} as the ServerSocket to the constructor must
     * result in a {@link NullPointerException}. This validates defensive
     * programming in the super‑class.
     */
    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullServerSocket() {
        new RemoteReceiverServerListener(null);
    }

    /**
     * Helper subclass that makes the protected {@code createClient} method
     * accessible for testing.
     */
    private static class TestableRemoteReceiverServerListener extends RemoteReceiverServerListener {
        TestableRemoteReceiverServerListener(ServerSocket ss) {
            super(ss);
        }

        RemoteReceiverClient publicCreateClient(String id, Socket socket) throws IOException {
            return super.createClient(id, socket);
        }
    }

    /**
     * Additional sanity check: ensure that a client created via the factory
     * can accept a queue and successfully {@code offer()} an event.
     */
    @Test
    public void testClientQueueInteraction() throws Exception {
        // Setup a connected socket pair
        try (ServerSocket tempServer = new ServerSocket(0);
             Socket clientSide = new Socket("localhost", tempServer.getLocalPort())) {

            Socket serverSide = tempServer.accept();

            TestableRemoteReceiverServerListener testableListener =
                    new TestableRemoteReceiverServerListener(serverSocket);

            RemoteReceiverClient client = testableListener.publicCreateClient("queue-test", serverSide);
            assertNotNull(client);

            // The client implements ContextAware – we can ignore context for this test
            BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
            client.setQueue(queue);

            String testEvent = "test-event";
            boolean offered = client.offer(testEvent);
            assertTrue("client.offer should return true for a non‑full queue", offered);
            assertEquals("Queue must contain the offered event", testEvent, queue.take());
        }
    }
}
