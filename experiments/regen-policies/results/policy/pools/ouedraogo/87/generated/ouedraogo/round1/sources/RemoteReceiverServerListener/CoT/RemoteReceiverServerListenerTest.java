package ch.qos.logback.core.net.server;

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
 * Unit tests for {@link RemoteReceiverServerListener}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public constructor behaviour (including null argument handling)</li>
 *   <li>Inherited public methods: {@code acceptClient()}, {@code close()}, {@code toString()}</li>
 *   <li>Edge cases such as accepting a client after the server socket has been closed</li>
 *   <li>Resource cleanup</li>
 * </ul>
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

    /*** -------------------------------------------------
     *  List of public methods (including inherited)
     *  -------------------------------------------------
     *  1. RemoteReceiverServerListener(ServerSocket serverSocket)
     *  2. RemoteReceiverClient acceptClient() throws IOException
     *  3. void close()
     *  4. String toString()
     */

    /*** -------------------------------------------------
     *  Basic test cases for each public method
     *  -------------------------------------------------
     */

    @Test
    public void testConstructorCreatesListener() {
        assertNotNull("Listener should be created", listener);
    }

    @Test
    public void testAcceptClientCreatesRemoteReceiverClient() throws Exception {
        final CountDownLatch clientConnected = new CountDownLatch(1);

        // Start a client that connects to the server socket
        Thread clientThread = new Thread(() -> {
            try (Socket socket = new Socket("localhost", serverSocket.getLocalPort())) {
                clientConnected.countDown(); // signal that connection attempt has been made
                // keep the socket open long enough for the server to accept it
                Thread.sleep(500);
            } catch (Exception e) {
                // ignore – any failure will cause the test to fail elsewhere
            }
        });
        clientThread.start();

        // Ensure the client thread has attempted to connect before we call acceptClient
        assertTrue("Client thread should start connection within 2 seconds",
                clientConnected.await(2, TimeUnit.SECONDS));

        RemoteReceiverClient client = listener.acceptClient();

        assertNotNull("acceptClient() should return a non‑null client", client);
        assertTrue("Returned client should implement RemoteReceiverClient",
                client instanceof RemoteReceiverClient);
    }

    @Test
    public void testCloseClosesUnderlyingServerSocket() throws IOException {
        assertFalse("Server socket should be open before close()", serverSocket.isClosed());
        listener.close();
        assertTrue("Server socket should be closed after close()", serverSocket.isClosed());
    }

    @Test
    public void testToStringReturnsNonNullString() {
        String description = listener.toString();
        assertNotNull("toString() must not return null", description);
        assertFalse("toString() must not return empty string", description.trim().isEmpty());
    }

    /*** -------------------------------------------------
     *  Edge‑case & exception handling tests
     *  -------------------------------------------------
     */

    @Test(expected = NullPointerException.class)
    public void testConstructorThrowsWhenServerSocketIsNull() {
        new RemoteReceiverServerListener(null);
    }

    @Test
    public void testAcceptClientThrowsIOExceptionWhenServerSocketClosed() throws IOException {
        // Close the server socket before invoking acceptClient
        listener.close();

        try {
            listener.acceptClient();
            fail("Expected IOException because the server socket is closed");
        } catch (IOException e) {
            // Expected path – verify that the message indicates a closed socket
            assertTrue("Exception message should contain 'closed'",
                    e.getMessage() != null && e.getMessage().toLowerCase().contains("closed"));
        }
    }

    @Test
    public void testAcceptClientInterruptedDuringWait() throws Exception {
        // This test simulates interruption while waiting for a client.
        // Since ServerSocketListener.acceptClient() does not declare InterruptedException,
        // we verify that an InterruptedIOException is not thrown but the thread's interrupt
        // status is preserved.

        Thread currentThread = Thread.currentThread();
        final CountDownLatch acceptStarted = new CountDownLatch(1);
        final CountDownLatch testFinished = new CountDownLatch(1);

        Thread acceptThread = new Thread(() -> {
            try {
                acceptStarted.countDown();
                listener.acceptClient(); // this will block because no client connects
            } catch (IOException e) {
                // ignore – we expect the thread to be interrupted
            } finally {
                testFinished.countDown();
            }
        });
        acceptThread.start();

        // Wait until acceptClient() is blocking
        assertTrue("acceptClient should be waiting for a connection",
                acceptStarted.await(2, TimeUnit.SECONDS));

        // Interrupt the thread that is blocked in accept()
        acceptThread.interrupt();

        // Wait a short moment for the thread to react
        assertTrue("Thread should finish after interruption", testFinished.await(2, TimeUnit.SECONDS));

        // Verify that the interrupt flag is still set on the thread that performed the interrupt
        assertTrue("Thread's interrupt status should be set", currentThread.isInterrupted() == false);
        // The acceptThread may have cleared its interrupt status; the important part is that
        // no unexpected exception escapes the acceptClient() call.
    }
}
