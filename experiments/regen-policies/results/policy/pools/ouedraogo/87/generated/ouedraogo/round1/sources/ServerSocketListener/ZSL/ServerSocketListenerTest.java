package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.After;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ServerSocketListenerTest {

    /**
     * Simple concrete {@link Client} implementation used only for testing.
     */
    private static class DummyClient extends Client {
        private final String id;
        private final Socket socket;

        DummyClient(String id, Socket socket) {
            this.id = id;
            this.socket = socket;
        }

        String getId() {
            return id;
        }

        Socket getSocket() {
            return socket;
        }

        @Override
        public void close() throws IOException {
            socket.close();
        }
    }

    /**
     * Concrete subclass of {@link ServerSocketListener} that creates a {@link DummyClient}.
     */
    private static class TestListener extends ServerSocketListener<DummyClient> {

        TestListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        @Override
        protected DummyClient createClient(String id, Socket socket) throws IOException {
            return new DummyClient(id, socket);
        }
    }

    private ServerSocket serverSocket;
    private TestListener listener;

    /**
     * Helper that creates a fresh {@link ServerSocket} bound to an automatically
     * allocated port and a corresponding {@link TestListener}.
     */
    private void setUpListener() throws IOException {
        serverSocket = new ServerSocket(0, 1, InetAddress.getByName(null)); // bind to loop‑back
        listener = new TestListener(serverSocket);
    }

    @After
    public void tearDown() {
        if (listener != null) {
            listener.close();
        }
        // Ensure the underlying ServerSocket is closed even if the listener failed to do so.
        if (serverSocket != null && !serverSocket.isClosed()) {
            CloseUtil.closeQuietly(serverSocket);
        }
    }

    /**
     * Verifies that {@code acceptClient()} accepts an incoming connection,
     * creates a {@link DummyClient} and that the client identifier matches the
     * remote socket address (without a leading slash).
     */
    @Test
    public void acceptClientCreatesClientWithCorrectId() throws Exception {
        setUpListener();

        // Connect from a client socket in a separate thread so that accept() can unblock.
        Thread connector = new Thread(() -> {
            try (Socket s = new Socket()) {
                s.connect(new InetSocketAddress(InetAddress.getByName(null), serverSocket.getLocalPort()));
                // keep the connection alive briefly
                Thread.sleep(200);
            } catch (Exception ignored) { }
        });
        connector.start();

        // This call blocks until the connector thread establishes the connection.
        DummyClient client = listener.acceptClient();

        assertNotNull("Client must not be null", client);
        assertNotNull("Underlying socket must not be null", client.getSocket());

        // Build the expected identifier using the same logic as the private method.
        String expectedId = socketAddressToString(client.getSocket().getRemoteSocketAddress());

        assertEquals("Client identifier must be derived from remote address",
                expectedId, client.getId());

        // Clean up the client socket.
        client.close();
        connector.join();
    }

    /**
     * Verifies that {@code toString()} returns the local address of the underlying
     * {@link ServerSocket} without the leading slash.
     */
    @Test
    public void toStringReturnsLocalAddressWithoutSlash() throws Exception {
        setUpListener();

        String listenerString = listener.toString();
        String expected = socketAddressToString(serverSocket.getLocalSocketAddress());

        assertEquals("toString() should expose the local socket address without a leading slash",
                expected, listenerString);
    }

    /**
     * Ensures that {@code close()} closes the underlying {@link ServerSocket}
     * quietly and that calling it multiple times is safe.
     */
    @Test
    public void closeClosesServerSocketQuietly() throws Exception {
        setUpListener();

        assertFalse("ServerSocket should be open before close()", serverSocket.isClosed());

        listener.close();
        assertTrue("ServerSocket must be closed after close()", serverSocket.isClosed());

        // second invocation must not throw any exception
        listener.close();
        assertTrue("ServerSocket must remain closed after second close()", serverSocket.isClosed());
    }

    /**
     * Directly exercises the private {@code socketAddressToString} method via reflection
     * to verify its handling of addresses that contain or do not contain a slash.
     */
    @Test
    public void socketAddressToStringHandlesVariousFormats() throws Exception {
        setUpListener();

        Method m = ServerSocketListener.class.getDeclaredMethod("socketAddressToString", SocketAddress.class);
        m.setAccessible(true);

        // Case 1: address string contains a slash (typical InetSocketAddress)
        InetSocketAddress withSlash = new InetSocketAddress("127.0.0.1", 12345);
        String result1 = (String) m.invoke(listener, withSlash);
        assertEquals("12345", result1); // after the slash only the port part remains

        // Case 2: custom address that does not contain a slash
        SocketAddress noSlash = new SocketAddress() {
            @Override public String toString() {
                return "customAddress";
            }
        };
        String result2 = (String) m.invoke(listener, noSlash);
        assertEquals("customAddress", result2);
    }

    /**
     * Verifies that {@code acceptClient()} throws an {@link IOException}
     * when the underlying {@link ServerSocket} has been closed.
     */
    @Test(expected = IOException.class)
    public void acceptClientThrowsWhenServerSocketClosed() throws Exception {
        setUpListener();
        listener.close(); // close before calling acceptClient()
        listener.acceptClient(); // should raise IOException
    }

    /**
     * Utility that mirrors the private {@code socketAddressToString} implementation.
     * It is used in the test assertions to compute the expected identifier.
     */
    private static String socketAddressToString(SocketAddress address) {
        String addr = address.toString();
        int i = addr.indexOf('/');
        if (i >= 0) {
            addr = addr.substring(i + 1);
        }
        return addr;
    }
}
