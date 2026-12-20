package ch.qos.logback.core.net.server;
import ch.qos.logback.core.spi.ContextAware;


import ch.qos.logback.core.net.server.RemoteReceiverServerListener;
import ch.qos.logback.core.net.server.RemoteReceiverClient;
import ch.qos.logback.core.net.server.ServerSocketListener;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.io.Serializable;
import java.lang.reflect.Method;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link RemoteReceiverServerListener}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction and {@code toString()}</li>
 *   <li>Protected {@code createClient(..)} method (via reflection)</li>
 *   <li>Successful {@code acceptClient()} handling a real socket connection</li>
 *   <li>Behaviour after {@code close()} – both {@code acceptClient()} and socket state</li>
 * </ul>
 *
 * No mocking frameworks are used; real {@link ServerSocket} and {@link Socket}
 * instances are created.  The only reflective access is to the protected
 * {@code createClient} method, which is permitted because the test suite
 * operates within the same package.
 */
public class RemoteReceiverServerListenerTest {

    private ServerSocket serverSocket;
    private RemoteReceiverServerListener listener;

    @Before
    public void setUp() throws IOException {
        // Bind to an arbitrary free port (port 0) on the loop‑back interface.
        serverSocket = new ServerSocket(0);
        listener = new RemoteReceiverServerListener(serverSocket);
    }

    @After
    public void tearDown() throws IOException {
        // Ensure resources are released even if a test fails.
        if (!serverSocket.isClosed()) {
            serverSocket.close();
        }
        listener.close(); // defensive – close is idempotent.
    }

    /** --------------------------------------------------------------
     *  1. Constructor & toString()
     *  ----------------------------------------------------------- */
    @Test
    public void constructor_shouldStoreServerSocket_andToStringShouldBeNonNull() {
        assertNotNull("Listener must not be null after construction", listener);
        assertFalse("Underlying ServerSocket must be open", serverSocket.isClosed());

        String description = listener.toString();
        assertNotNull("toString() must not return null", description);
        // The default implementation in ServerSocketListener delegates to
        // Object.toString(), but we at least expect the class name to appear.
        assertTrue("toString() should contain class name",
                description.contains(RemoteReceiverServerListener.class.getSimpleName()));
    }

    /** --------------------------------------------------------------
     *  2. Protected createClient(..) – exercised via reflection
     *  ----------------------------------------------------------- */
    @Test
    public void createClient_shouldReturnRemoteReceiverStreamClientInstance() throws Exception {
        // Prepare a dummy socket (connected to the server socket)
        Socket dummySocket = new Socket(serverSocket.getInetAddress(), serverSocket.getLocalPort());

        // Access the protected method via reflection.
        Method createClientMethod = ServerSocketListener.class
                .getDeclaredMethod("createClient", String.class, Socket.class);
        createClientMethod.setAccessible(true);

        // Invoke the method.
        Object clientObj = createClientMethod.invoke(listener, "client-1", dummySocket);

        // Verify the returned object implements the expected interfaces.
        assertNotNull("createClient must not return null", clientObj);
        assertTrue("Returned object must be a RemoteReceiverClient",
                clientObj instanceof RemoteReceiverClient);
        assertTrue("Returned object must also be a Runnable (via Client)",
                clientObj instanceof Runnable);

        // Clean up the socket used for the test.
        dummySocket.close();
    }

    /** --------------------------------------------------------------
     *  3. acceptClient() – normal path with a real client connection
     *  ----------------------------------------------------------- */
    @Test
    public void acceptClient_shouldCreateClientWhenRemoteConnects() throws Exception {
        // Start a thread that will connect to the server socket after a short delay.
        Thread connector = new Thread(() -> {
            try {
                // Small sleep to increase the chance that acceptClient() is already waiting.
                Thread.sleep(50);
                new Socket(serverSocket.getInetAddress(), serverSocket.getLocalPort()).close();
            } catch (Exception ignored) {
            }
        });
        connector.start();

        // This call blocks until the above thread connects.
        RemoteReceiverClient client = listener.acceptClient();

        assertNotNull("acceptClient must return a non‑null client", client);
        assertTrue("Client must be an instance of RemoteReceiverClient",
                client instanceof RemoteReceiverClient);

        // Verify that the client can be used as a ContextAware (no‑op checks).
        assertNull("Context should be null before any setContext call",
                ((ContextAware) client).getContext());

        // Clean up the client (it implements Closeable via Client).
        client.close();
        connector.join();
    }

    /** --------------------------------------------------------------
     *  4. acceptClient() after listener has been closed – expect IOException
     *  ----------------------------------------------------------- */
    @Test(expected = IOException.class)
    public void acceptClient_afterClose_shouldThrowIOException() throws Exception {
        // Close the listener first.
        listener.close();

        // The underlying ServerSocket is now closed; acceptClient must fail.
        listener.acceptClient();
    }

    /** --------------------------------------------------------------
     *  5. close() – idempotent and verifies ServerSocket state
     *  ----------------------------------------------------------- */
    @Test
    public void close_shouldCloseUnderlyingServerSocket_andBeIdempotent() throws IOException {
        assertFalse("ServerSocket should be open before close()", serverSocket.isClosed());

        listener.close();

        assertTrue("ServerSocket must be closed after close()", serverSocket.isClosed());

        // Calling close again must not throw an exception.
        listener.close();
        assertTrue("ServerSocket remains closed after second close()", serverSocket.isClosed());
    }

    /** --------------------------------------------------------------
     *  6. Integration test – client receives a queue and can offer events
     *  ----------------------------------------------------------- */
    @Test
    public void clientShouldAcceptQueueAndOfferSerializableEvent() throws Exception {
        // Prepare a client connection (same pattern as test 3).
        Thread connector = new Thread(() -> {
            try {
                Thread.sleep(50);
                new Socket(serverSocket.getInetAddress(), serverSocket.getLocalPort()).close();
            } catch (Exception ignored) {
            }
        });
        connector.start();

        RemoteReceiverClient client = listener.acceptClient();

        // Prepare a simple serializable payload.
        BlockingQueue<Serializable> queue = new ArrayBlockingQueue<>(10);
        ((RemoteReceiverClient) client).setQueue(queue);

        String payload = "test-event";
        boolean offered = ((RemoteReceiverClient) client).offer(payload);
        assertTrue("offer should succeed when queue has capacity", offered);
        assertEquals("Queue must contain the offered payload", payload, queue.take());

        client.close();
        connector.join();
    }
}
