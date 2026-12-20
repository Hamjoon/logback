package ch.qos.logback.core.net.server;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.io.Serializable;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.Assert.*;

public class RemoteReceiverServerListenerTest {

    private ServerSocket serverSocket;
    private RemoteReceiverServerListener listener;

    @Before
    public void setUp() throws IOException {
        // bind to an ephemeral port
        serverSocket = new ServerSocket(0);
        listener = new RemoteReceiverServerListener(serverSocket);
    }

    @After
    public void tearDown() throws IOException {
        // make sure everything is closed even if a test failed
        if (listener != null) {
            listener.close();
        }
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
    }

    /**
     * Verify that {@link RemoteReceiverServerListener#close()} actually closes the
     * underlying {@link ServerSocket}.
     */
    @Test
    public void testCloseClosesServerSocket() throws IOException {
        assertFalse("ServerSocket should be open before close()", serverSocket.isClosed());

        listener.close();

        assertTrue("ServerSocket should be closed after listener.close()", serverSocket.isClosed());
    }

    /**
     * The {@code toString()} implementation should never return {@code null}
     * and should contain the class name (a reasonable contract for a listener).
     */
    @Test
    public void testToStringIsNonNullAndDescriptive() {
        String description = listener.toString();
        assertNotNull("toString() must not return null", description);
        assertTrue("toString() should contain class name",
                description.contains(RemoteReceiverServerListener.class.getSimpleName()));
    }

    /**
     * The protected {@code createClient} method must create a concrete
     * {@link RemoteReceiverClient} – specifically a {@link RemoteReceiverStreamClient}.
     */
    @Test
    public void testCreateClientReturnsRemoteReceiverStreamClient() throws Exception {
        // Set up a real socket pair (client -> server)
        Socket clientSide = new Socket("localhost", serverSocket.getLocalPort());
        Socket serverSide = serverSocket.accept(); // this blocks until the client connects

        // Use reflection to access the protected createClient method
        Method createClientMethod = RemoteReceiverServerListener.class
                .getDeclaredMethod("createClient", String.class, Socket.class);
        createClientMethod.setAccessible(true);

        // Invoke the method
        Object clientObj = createClientMethod.invoke(listener, "test-id", serverSide);

        assertNotNull("createClient must not return null", clientObj);
        assertTrue("Returned object must implement RemoteReceiverClient",
                clientObj instanceof RemoteReceiverClient);
        assertTrue("Returned object must be a RemoteReceiverStreamClient",
                clientObj.getClass().getSimpleName().equals("RemoteReceiverStreamClient"));

        // Clean up sockets
        clientSide.close();
        // serverSide is owned by the client object; close via the client interface
        ((Client) clientObj).close();
    }

    /**
     * Verify that {@link RemoteReceiverServerListener#acceptClient()} returns a
     * non‑null {@link RemoteReceiverClient} when a remote socket connects.
     *
     * This test exercises the whole accept‑client flow (ServerSocket → socket →
     * client creation).
     */
    @Test
    public void testAcceptClientCreatesRemoteReceiverClient() throws Exception {
        // Start a thread that will connect to the listening ServerSocket
        Thread connector = new Thread(() -> {
            try {
                // Connect to the listener's ServerSocket
                new Socket("localhost", serverSocket.getLocalPort()).close();
            } catch (IOException ignored) {
                // Ignored – any failure will be reported by the test thread
            }
        });
        connector.start();

        // Accept the client – this should unblock once the connector thread connects
        RemoteReceiverClient client = listener.acceptClient();

        assertNotNull("acceptClient must return a non‑null client", client);
        assertTrue("Returned client must be a RemoteReceiverClient",
                client instanceof RemoteReceiverClient);
        assertTrue("Returned client must be a RemoteReceiverStreamClient",
                client.getClass().getSimpleName().equals("RemoteReceiverStreamClient"));

        // The client should be closeable without throwing
        client.close();

        // Ensure the connector thread has finished
        connector.join();
    }

    /**
     * Verify that a {@link RemoteReceiverClient} created by the listener can
     * successfully accept events via its {@code offer} method when a queue is
     * provided.
     *
     * This test does not mock any library interfaces – it uses the real
     * implementation classes.
     */
    @Test
    public void testClientQueueInteraction() throws Exception {
        // Build a socket pair as in the createClient test
        Socket clientSide = new Socket("localhost", serverSocket.getLocalPort());
        Socket serverSide = serverSocket.accept();

        // Create the client via reflection
        Method createClientMethod = RemoteReceiverServerListener.class
                .getDeclaredMethod("createClient", String.class, Socket.class);
        createClientMethod.setAccessible(true);
        RemoteReceiverClient client = (RemoteReceiverClient) createClientMethod.invoke(listener, "queue-test", serverSide);

        // Prepare a queue and inject it into the client
        BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
        client.setQueue(queue);

        // Offer a dummy serializable event
        String dummyEvent = "test-event";
        boolean offered = client.offer(dummyEvent);

        assertTrue("client.offer should return true for a successful enqueue", offered);
        assertEquals("The queue should contain exactly the offered event", dummyEvent, queue.take());

        // Clean up
        clientSide.close();
        client.close();
    }
}
