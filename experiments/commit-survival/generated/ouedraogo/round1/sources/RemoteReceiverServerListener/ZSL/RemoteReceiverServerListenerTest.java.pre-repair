package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.io.Serializable;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class RemoteReceiverServerListenerTest {

    private ServerSocket serverSocket;
    private TestableRemoteReceiverServerListener listener;

    /**
     * A concrete subclass that exposes the protected {@code createClient} method
     * for direct testing.
     */
    private static class TestableRemoteReceiverServerListener extends RemoteReceiverServerListener {
        TestableRemoteReceiverServerListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        RemoteReceiverClient createClientPublic(String id, Socket socket) throws IOException {
            return super.createClient(id, socket);
        }
    }

    @Before
    public void setUp() throws IOException {
        // 0 = any free port
        serverSocket = new ServerSocket(0);
        listener = new TestableRemoteReceiverServerListener(serverSocket);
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
     * Verify that the listener’s {@code toString()} returns a non‑null,
     * non‑empty description that contains the underlying ServerSocket’s
     * local address information.
     */
    @Test
    public void testToStringContainsServerInfo() {
        String description = listener.toString();
        assertNotNull("toString() should not return null", description);
        assertFalse("toString() should not be empty", description.trim().isEmpty());
        assertTrue("toString() should contain the server port",
                description.contains(String.valueOf(serverSocket.getLocalPort())));
    }

    /**
     * Directly test the protected {@code createClient} method via the
     * exposed public wrapper. The method should return a non‑null
     * {@link RemoteReceiverClient} instance that can accept a queue.
     */
    @Test
    public void testCreateClientReturnsRemoteReceiverClient() throws IOException {
        // Use a dummy socket that connects back to the listener’s server socket.
        try (Socket dummySocket = new Socket("localhost", serverSocket.getLocalPort())) {
            RemoteReceiverClient client = listener.createClientPublic("test-id", dummySocket);
            assertNotNull("createClient should not return null", client);
            // The returned object must implement RemoteReceiverClient
            assertTrue("Returned object must be a RemoteReceiverClient",
                    client instanceof RemoteReceiverClient);
            // Verify that the client can accept a queue (no exception should be thrown)
            client.setQueue(new java.util.concurrent.LinkedBlockingQueue<Serializable>());
        }
    }

    /**
     * Integration test for {@code acceptClient()}. The listener should accept a
     * real TCP connection and return a {@link RemoteReceiverClient} instance.
     */
    @Test
    public void testAcceptClientReturnsConnectedClient() throws Exception {
        final CountDownLatch acceptCalled = new CountDownLatch(1);
        final RemoteReceiverClient[] acceptedClient = new RemoteReceiverClient[1];
        final Exception[] acceptException = new Exception[1];

        // Run acceptClient() in a separate thread because it blocks until a connection arrives.
        Thread acceptThread = new Thread(() -> {
            try {
                acceptCalled.countDown(); // signal that we are about to block on accept
                RemoteReceiverClient client = listener.acceptClient();
                acceptedClient[0] = client;
            } catch (Exception e) {
                acceptException[0] = e;
            }
        }, "Accept-Thread");
        acceptThread.start();

        // Ensure the accept thread has started and is blocking.
        assertTrue("Accept thread should start quickly", acceptCalled.await(2, TimeUnit.SECONDS));

        // Connect a client socket to trigger the accept.
        try (Socket clientSocket = new Socket("localhost", serverSocket.getLocalPort())) {
            // Give the accept thread a moment to process the connection.
            acceptThread.join(2000);
        }

        // Verify no exception was thrown.
        assertNull("acceptClient() should not throw an exception", acceptException[0]);

        // Verify that a client was returned and it implements the expected interface.
        RemoteReceiverClient client = acceptedClient[0];
        assertNotNull("acceptClient should return a non‑null client", client);
        assertTrue("Returned client must be a RemoteReceiverClient",
                client instanceof RemoteReceiverClient);
    }

    /**
     * After {@code close()} is invoked, subsequent calls to {@code acceptClient()}
     * must fail with an {@link IOException}.
     */
    @Test
    public void testAcceptClientAfterCloseThrowsIOException() throws IOException, InterruptedException {
        listener.close();
        try {
            listener.acceptClient();
            fail("Expected IOException after listener is closed");
        } catch (IOException e) {
            // Expected path
        }
    }

    /**
     * Verify that {@code close()} actually closes the underlying ServerSocket.
     */
    @Test
    public void testCloseClosesUnderlyingServerSocket() throws IOException {
        assertFalse("ServerSocket should be open before close()", serverSocket.isClosed());
        listener.close();
        assertTrue("ServerSocket should be closed after close()", serverSocket.isClosed());
    }
}
