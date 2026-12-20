package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ServerSocketListenerTest {

    /**
     * Minimal concrete listener used only for testing the behaviour of
     * {@link ServerSocketListener}. It simply returns the accepted {@link Socket}
     * as the client object and records the identifier string that was generated
     * from the remote address.
     */
    private static class TestListener extends ServerSocketListener<Object> {
        volatile String capturedId;
        volatile Socket capturedSocket;

        TestListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        @Override
        protected Object createClient(String id, Socket socket) throws IOException {
            // keep the values for later verification
            this.capturedId = id;
            this.capturedSocket = socket;
            // for the purpose of the test we simply return the socket itself
            return socket;
        }
    }

    /**
     * Helper that creates a listening {@link ServerSocket} bound to an
     * automatically‑chosen free port.
     */
    private ServerSocket createListeningServerSocket() throws IOException {
        ServerSocket ss = new ServerSocket(0); // 0 => any free port
        ss.setReuseAddress(true);
        return ss;
    }

    /**
     * Verifies that {@code acceptClient()} returns the socket supplied by the
     * underlying {@link ServerSocket} and that the identifier string is the
     * remote address without the leading '/'.
     */
    @Test
    public void testAcceptClientReturnsSocketAndIdIsCorrect() throws Exception {
        ServerSocket serverSocket = createListeningServerSocket();
        TestListener listener = new TestListener(serverSocket);

        // Synchronise the accept thread with the client connection thread
        CountDownLatch clientConnected = new CountDownLatch(1);
        CountDownLatch acceptReturned = new CountDownLatch(1);

        // Thread that will call acceptClient()
        Thread acceptThread = new Thread(() -> {
            try {
                Object client = listener.acceptClient();
                // client must be the same socket we created in the client thread
                assertTrue(client instanceof Socket);
                acceptReturned.countDown();
            } catch (IOException e) {
                fail("acceptClient threw an exception: " + e.getMessage());
            }
        });
        acceptThread.start();

        // Give the accept thread a moment to block on accept()
        Thread.sleep(100);

        // Connect a client socket to the server socket
        Socket clientSocket = new Socket();
        clientSocket.connect(new InetSocketAddress(InetAddress.getLoopbackAddress(),
                serverSocket.getLocalPort()));
        clientConnected.countDown();

        // Wait for the accept thread to finish
        assertTrue("acceptClient did not return in time",
                acceptReturned.await(2, TimeUnit.SECONDS));

        // Verify that the listener captured the correct identifier
        String expectedId = listener.capturedSocket.getRemoteSocketAddress().toString();
        // socketAddressToString strips a leading '/' if present
        if (expectedId.startsWith("/")) {
            expectedId = expectedId.substring(1);
        }
        assertEquals("Identifier derived from remote address is wrong",
                expectedId, listener.capturedId);

        // Clean‑up
        clientSocket.close();
        listener.close();
    }

    /**
     * Checks that {@code toString()} returns the local address of the underlying
     * {@link ServerSocket} without the leading '/'.
     */
    @Test
    public void testToStringFormatsLocalAddress() throws IOException {
        ServerSocket serverSocket = createListeningServerSocket();
        TestListener listener = new TestListener(serverSocket);

        String toStringResult = listener.toString();
        String expected = serverSocket.getLocalSocketAddress().toString();
        if (expected.startsWith("/")) {
            expected = expected.substring(1);
        }
        assertEquals("toString() should return the formatted local address",
                expected, toStringResult);

        listener.close();
    }

    /**
     * Ensures that {@code close()} delegates to {@link CloseUtil#closeQuietly}
     * and that the underlying {@link ServerSocket} is actually closed.
     */
    @Test
    public void testCloseClosesUnderlyingServerSocket() throws IOException {
        ServerSocket serverSocket = createListeningServerSocket();
        TestListener listener = new TestListener(serverSocket);

        assertFalse("ServerSocket should be open before close()", serverSocket.isClosed());
        listener.close();
        assertTrue("ServerSocket should be closed after close()", serverSocket.isClosed());
    }

    /**
     * Simulates an I/O error during {@code acceptClient()} by closing the
     * {@link ServerSocket} before invoking the method. The expected result is
     * an {@link IOException}.
     */
    @Test(expected = IOException.class)
    public void testAcceptClientThrowsIOExceptionWhenServerSocketClosed() throws Exception {
        ServerSocket serverSocket = createListeningServerSocket();
        TestListener listener = new TestListener(serverSocket);
        // Close the server socket to force an IOException on accept()
        serverSocket.close();

        // This call must throw IOException
        listener.acceptClient();
    }

    /**
     * Verifies the private {@code socketAddressToString} handling of an address
     * that does **not** contain a '/' character. We reach the method via
     * reflection because it is private.
     */
    @Test
    public void testSocketAddressToStringWithoutSlash() throws Exception {
        ServerSocket serverSocket = createListeningServerSocket();
        TestListener listener = new TestListener(serverSocket);

        // Create a dummy SocketAddress whose toString does not contain '/'
        java.net.SocketAddress dummyAddress = new java.net.SocketAddress() {
            @Override
            public String toString() {
                return "plainAddress";
            }
        };

        java.lang.reflect.Method m = ServerSocketListener.class
                .getDeclaredMethod("socketAddressToString", java.net.SocketAddress.class);
        m.setAccessible(true);
        String result = (String) m.invoke(listener, dummyAddress);
        assertEquals("socketAddressToString should return the original string when no '/' is present",
                "plainAddress", result);
    }
}
