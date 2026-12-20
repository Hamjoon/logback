package ch.qos.logback.core.net.server;

import org.junit.After;
import org.junit.Test;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link RemoteReceiverServerListener}.
 *
 * The tests exercise the concrete behaviour of the listener:
 * <ul>
 *   <li>acceptClient() creates a {@link RemoteReceiverClient} instance when a remote
 *       socket connects.</li>
 *   <li>close() shuts down the underlying {@link ServerSocket} and causes subsequent
 *       acceptClient() calls to fail with an {@link IOException}.</li>
 *   <li>toString() returns a meaningful description that contains the class name and
 *       the bound port.</li>
 * </ul>
 *
 * No mocking frameworks are used – only real {@link ServerSocket} and {@link Socket}
 * objects are created, as required by the task description.
 */
public class RemoteReceiverServerListenerTest {

    /** Server socket used by the tests; created per test to avoid port clashes. */
    private ServerSocket serverSocket;

    /** Listener under test; created after {@link #serverSocket} is bound. */
    private RemoteReceiverServerListener listener;

    /** Helper to clean up resources after each test. */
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
     * Verifies that {@link RemoteReceiverServerListener#acceptClient()} returns a
     * non‑null {@link RemoteReceiverClient} instance when a remote socket connects.
     *
     * The test creates a server socket bound to an OS‑chosen free port (port 0),
     * starts the listener, and then spawns a client thread that connects to the
     * server.  The acceptClient() call blocks until the connection arrives.
     */
    @Test
    public void testAcceptClientCreatesRemoteReceiverClient() throws Exception {
        // 1. Set up a real server socket on an arbitrary free port.
        serverSocket = new ServerSocket(0); // 0 ⇒ any free port
        int port = serverSocket.getLocalPort();

        // 2. Instantiate the listener with the real server socket.
        listener = new RemoteReceiverServerListener(serverSocket);

        // 3. Prepare a latch so the test knows when the client thread has finished
        //    connecting – this avoids race conditions where acceptClient() returns
        //    before the client has actually been created.
        CountDownLatch clientConnected = new CountDownLatch(1);

        // 4. Start a background thread that will act as the remote client.
        Thread clientThread = new Thread(() -> {
            try (Socket socket = new Socket("localhost", port)) {
                // The mere act of opening the socket is enough to unblock acceptClient().
                clientConnected.countDown();
                // Keep the socket open for a short moment so the server side can
                // perform any I/O (RemoteReceiverStreamClient reads from the socket).
                Thread.sleep(200);
            } catch (Exception e) {
                // In a test environment we simply print the stack trace;
                // any failure will cause the test to timeout/fail.
                e.printStackTrace();
            }
        }, "RemoteReceiverTest-ClientThread");
        clientThread.start();

        // 5. Ensure the client thread has actually attempted the connection before we
        //    call acceptClient().  This is not strictly required because acceptClient()
        //    blocks, but it makes the test deterministic and avoids flaky timing.
        assertTrue("Client thread did not start connection in time",
                clientConnected.await(2, TimeUnit.SECONDS));

        // 6. Call the method under test.
        RemoteReceiverClient client = listener.acceptClient();

        // 7. Verify the returned object.
        assertNotNull("acceptClient() should never return null", client);
        assertTrue("Returned client must implement RemoteReceiverClient",
                client instanceof RemoteReceiverClient);
        // No further behaviour is defined for RemoteReceiverClient in this class,
        // so we limit the assertions to type and non‑nullity.

        // 8. Clean up the client thread.
        clientThread.join(1000);
        assertFalse("Client thread should have terminated", clientThread.isAlive());
    }

    /**
     * Verifies that after {@link RemoteReceiverServerListener#close()} is called,
     * any subsequent call to {@code acceptClient()} throws an {@link IOException}.
     *
     * The test closes the listener first and then attempts to accept a client.
     * The expected outcome is an exception because the underlying {@link ServerSocket}
     * is no longer bound.
     */
    @Test
    public void testClosePreventsFurtherAccept() throws Exception {
        // Set up a server socket and listener.
        serverSocket = new ServerSocket(0);
        listener = new RemoteReceiverServerListener(serverSocket);

        // Close the listener – this should also close the underlying ServerSocket.
        listener.close();

        // The ServerSocket is now closed; acceptClient() must fail.
        try {
            listener.acceptClient();
            fail("Expected IOException after listener has been closed");
        } catch (IOException expected) {
            // Expected path – optionally verify the message contains "closed".
            assertThat(expected.getMessage(), Matchers.containsString("closed"));
        }
    }

    /**
     * Checks that {@link RemoteReceiverServerListener#toString()} returns a string
     * containing the class name and the local port of the wrapped {@link ServerSocket}.
     *
     * This is a lightweight sanity check; the exact format is not part of the public
     * contract, but a useful implementation includes these details.
     */
    @Test
    public void testToStringContainsClassNameAndPort() throws IOException {
        serverSocket = new ServerSocket(0);
        int port = serverSocket.getLocalPort();
        listener = new RemoteReceiverServerListener(serverSocket);

        String description = listener.toString();

        assertNotNull("toString() should never return null", description);
        assertTrue("toString() should contain the class name",
                description.contains(RemoteReceiverServerListener.class.getSimpleName()));
        assertTrue("toString() should contain the bound port number",
                description.contains(String.valueOf(port)));
    }
}
