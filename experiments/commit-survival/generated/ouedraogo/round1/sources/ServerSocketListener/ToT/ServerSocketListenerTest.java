package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.After;
import org.junit.Test;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ServerSocketListenerTest {

    private ServerSocket serverSocket;
    private TestListener listener;

    /**
     * Minimal {@link Client} implementation used only for testing.
     */
    private static class DummyClient implements Client {
        // No behaviour required for the current tests.
    }

    /**
     * Concrete implementation of {@link ServerSocketListener} that records the
     * arguments passed to {@link #createClient(String, Socket)} and returns a
     * {@link DummyClient} instance.
     */
    private static class TestListener extends ServerSocketListener<Client> {

        String capturedId;
        Socket capturedSocket;

        TestListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        @Override
        protected Client createClient(String id, Socket socket) throws IOException {
            this.capturedId = id;
            this.capturedSocket = socket;
            return new DummyClient();
        }
    }

    /**
     * Helper that creates a fresh {@link ServerSocket} bound to an
     * automatically‑assigned port and a corresponding {@link TestListener}.
     */
    private void setUpListener() throws IOException {
        serverSocket = new ServerSocket(0, 50, InetAddress.getByName("127.0.0.1"));
        listener = new TestListener(serverSocket);
    }

    @After
    public void tearDown() {
        if (listener != null) {
            listener.close();
        }
        // Ensure the underlying socket is also closed in case the test
        // aborted before calling listener.close().
        CloseUtil.closeQuietly(serverSocket);
    }

    /**
     * Typical use case – a client connects, the listener accepts the connection,
     * creates a {@link Client} and returns it.
     */
    @Test
    public void acceptClient_returnsClientAndCorrectId() throws Exception {
        setUpListener();

        // Synchronisation point so that the accept call blocks until the client
        // socket is ready.
        CountDownLatch clientConnected = new CountDownLatch(1);

        // Start a thread that connects to the server socket.
        Thread clientThread = new Thread(() -> {
            try (Socket s = new Socket(serverSocket.getInetAddress(),
                    serverSocket.getLocalPort())) {
                clientConnected.countDown(); // signal that connection succeeded
                // Keep the socket open long enough for the accept to finish.
                Thread.sleep(200);
            } catch (Exception ignored) {
            }
        });
        clientThread.start();

        // Ensure the client thread has attempted to connect before we call accept.
        assertTrue("client thread did not connect in time",
                clientConnected.await(2, TimeUnit.SECONDS));

        // Accept the client.
        Client client = listener.acceptClient();

        // Verify that a non‑null client is returned.
        assertNotNull("acceptClient should return a non‑null client", client);

        // Verify that the listener captured the correct id (remote address without leading slash).
        String expectedId = listener.capturedSocket.getRemoteSocketAddress().toString();
        int slash = expectedId.indexOf('/');
        if (slash >= 0) {
            expectedId = expectedId.substring(slash + 1);
        }
        assertEquals("Captured id should be remote address without leading slash",
                expectedId, listener.capturedId);
    }

    /**
     * Error scenario – the underlying {@link ServerSocket} is closed before
     * {@code accept()} is invoked, causing an {@link IOException} to be
     * propagated.
     */
    @Test(expected = IOException.class)
    public void acceptClient_propagatesIOExceptionWhenServerSocketClosed() throws Exception {
        setUpListener();

        // Close the server socket to force an exception on accept().
        serverSocket.close();

        // This call must throw IOException.
        listener.acceptClient();
    }

    /**
     * Verifies that {@link ServerSocketListener#close()} closes the underlying
     * {@link ServerSocket} quietly (no exception is thrown and the socket is
     * marked as closed).
     */
    @Test
    public void close_closesUnderlyingServerSocketQuietly() throws Exception {
        setUpListener();

        assertFalse("Server socket should be open before close()", serverSocket.isClosed());

        listener.close();

        assertTrue("Server socket should be closed after close()", serverSocket.isClosed());
    }

    /**
     * {@link ServerSocketListener#toString()} should return a readable
     * representation of the local socket address without a leading slash.
     */
    @Test
    public void toString_returnsFormattedLocalAddress() throws Exception {
        setUpListener();

        String toStringResult = listener.toString();

        // The expected format is the same as ServerSocket#getLocalSocketAddress()
        // but stripped of any leading '/'.
        String expected = serverSocket.getLocalSocketAddress().toString();
        int slash = expected.indexOf('/');
        if (slash >= 0) {
            expected = expected.substring(slash + 1);
        }

        assertEquals("toString should return the formatted local address", expected, toStringResult);
    }

    /**
     * Edge case – verify that the private {@code socketAddressToString}
     * method behaves correctly when the address string does not contain a
     * slash. This is exercised indirectly via {@link #toString()} using a
     * custom {@link ServerSocket} bound to the loopback address where the
     * {@code toString()} of the address already lacks a leading slash.
     */
    @Test
    public void toString_handlesAddressWithoutSlash() throws Exception {
        // Bind to the loopback address using an IPv6 literal that yields an
        // address string without a leading '/' (e.g. "0:0:0:0:0:0:0:1").
        ServerSocket ipv6Socket = new ServerSocket(0, 50, InetAddress.getByName("::1"));
        TestListener ipv6Listener = new TestListener(ipv6Socket);

        try {
            String result = ipv6Listener.toString();

            // The address string for ::1:port does not contain a leading slash,
            // so the result should be exactly the address string.
            String expected = ipv6Socket.getLocalSocketAddress().toString();
            assertEquals("toString should return address unchanged when no leading slash",
                    expected, result);
        } finally {
            ipv6Listener.close(); // ensures the socket is closed
        }
    }
}
