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

    /*** 1. Public API extraction ***/
    // public RemoteReceiverServerListener(ServerSocket serverSocket)
    // public RemoteReceiverClient acceptClient() throws IOException
    // public void close()
    // public String toString()

    /*** 2. Basic functionality tests ***/

    @Test
    public void testConstructorWithValidServerSocket() {
        assertNotNull("Listener should be created", listener);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullServerSocket() {
        new RemoteReceiverServerListener(null);
    }

    @Test
    public void testToStringIsNotNullOrEmpty() {
        String s = listener.toString();
        assertNotNull("toString should not return null", s);
        assertFalse("toString should not be empty", s.trim().isEmpty());
    }

    @Test
    public void testAcceptClientReturnsRemoteReceiverClient() throws Exception {
        // Prepare a client that will connect to the server socket
        CountDownLatch clientConnected = new CountDownLatch(1);
        Thread clientThread = new Thread(() -> {
            try (Socket socket = new Socket("localhost", serverSocket.getLocalPort())) {
                clientConnected.countDown(); // signal that connection succeeded
                // keep the socket open long enough for the listener to accept it
                Thread.sleep(200);
            } catch (Exception ignored) {
            }
        });
        clientThread.start();

        // Ensure the client has attempted to connect
        assertTrue("Client should connect within timeout",
                clientConnected.await(2, TimeUnit.SECONDS));

        RemoteReceiverClient client = listener.acceptClient();
        assertNotNull("acceptClient should not return null", client);
        assertTrue("Returned client should be instance of RemoteReceiverClient",
                client instanceof RemoteReceiverClient);
    }

    @Test
    public void testAcceptClientThrowsAfterClose() throws IOException {
        listener.close();
        try {
            listener.acceptClient();
            fail("Expected IOException after listener is closed");
        } catch (IOException e) {
            // Expected path
        }
    }

    @Test
    public void testCloseIdempotent() throws IOException {
        listener.close();
        // second close should not throw
        listener.close();
        assertTrue("Underlying ServerSocket should be closed", serverSocket.isClosed());
    }

    /*** 3. Edge case & exception handling tests ***/

    @Test
    public void testAcceptClientInterruptedDuringWait() throws Exception {
        // This test simulates the situation where acceptClient is blocked on
        // ServerSocket.accept() and the thread is interrupted.
        // Since ServerSocketListener.acceptClient() does not declare InterruptedException,
        // the interruption should manifest as an IOException (SocketException).
        Thread acceptThread = new Thread(() -> {
            try {
                listener.acceptClient();
                fail("Expected IOException due to interruption");
            } catch (IOException e) {
                // Expected – the underlying ServerSocket throws SocketException when interrupted
                assertTrue(e.getMessage().contains("socket closed") ||
                           e.getMessage().contains("Interrupted"));
            }
        });
        acceptThread.start();

        // Give the accept thread a moment to block on accept()
        Thread.sleep(200);
        // Close the ServerSocket which unblocks accept()
        listener.close();

        // Wait for the thread to finish
        acceptThread.join(2000);
        assertFalse("Accept thread should have terminated", acceptThread.isAlive());
    }

    @Test
    public void testMultipleSequentialAccepts() throws Exception {
        final int clientCount = 3;
        CountDownLatch allConnected = new CountDownLatch(clientCount);

        // Start several client connections
        for (int i = 0; i < clientCount; i++) {
            new Thread(() -> {
                try (Socket s = new Socket("localhost", serverSocket.getLocalPort())) {
                    allConnected.countDown();
                    Thread.sleep(300);
                } catch (Exception ignored) {
                }
            }).start();
        }

        // Ensure all clients have connected
        assertTrue("All client sockets should connect", allConnected.await(2, TimeUnit.SECONDS));

        // Accept each client sequentially
        for (int i = 0; i < clientCount; i++) {
            RemoteReceiverClient client = listener.acceptClient();
            assertNotNull("acceptClient should return a non‑null client", client);
        }
    }
}
