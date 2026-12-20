package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ServerSocketListener;
import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketAddress;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ServerSocketListenerTest {

    /**
     * Minimal {@link Client} implementation used only for the purpose of these tests.
     */
    private static class DummyClient implements Client {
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
        public void close() {
            // Close the underlying socket quietly – mimics typical Client behaviour.
            CloseUtil.closeQuietly(socket);
        }
    }

    /**
     * Concrete implementation of the abstract {@link ServerSocketListener}
     * that creates {@link DummyClient} objects.
     */
    private static class TestServerSocketListener extends ServerSocketListener<DummyClient> {

        TestServerSocketListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        @Override
        protected DummyClient createClient(String id, Socket socket) throws IOException {
            return new DummyClient(id, socket);
        }
    }

    /**
     * Helper that converts a {@link SocketAddress} to the same format that
     * {@code ServerSocketListener.socketAddressToString} produces.
     */
    private static String addressToString(SocketAddress address) {
        String s = address.toString();
        int i = s.indexOf('/');
        if (i >= 0) {
            s = s.substring(i + 1);
        }
        return s;
    }

    @Test
    public void testAcceptClientReturnsClientWithCorrectId() throws Exception {
        // Bind a ServerSocket to an automatically allocated port.
        try (ServerSocket serverSocket = new ServerSocket(0)) {
            TestServerSocketListener listener = new TestServerSocketListener(serverSocket);

            // Connect a client socket in a separate thread so that accept() can unblock.
            Future<Socket> clientFuture = Executors.newSingleThreadExecutor().submit(() -> {
                Socket s = new Socket();
                s.connect(serverSocket.getLocalSocketAddress());
                return s;
            });

            // Accept the incoming connection.
            DummyClient client = listener.acceptClient();

            // Verify that the client identifier matches the remote address (without the leading slash).
            Socket remoteSocket = client.getSocket();
            String expectedId = addressToString(remoteSocket.getRemoteSocketAddress());
            assertEquals("Client id should be derived from the remote socket address", expectedId, client.getId());

            // The socket inside the client must be the same one returned by ServerSocket.accept().
            assertTrue("The client socket must be connected", remoteSocket.isConnected());

            // Clean up.
            client.close();
            clientFuture.get().close(); // close the socket created in the helper thread.
            listener.close();
        }
    }

    @Test
    public void testToStringReflectsLocalAddress() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(0)) {
            TestServerSocketListener listener = new TestServerSocketListener(serverSocket);
            String expected = addressToString(serverSocket.getLocalSocketAddress());
            assertEquals("toString() should return the local address without leading slash", expected, listener.toString());
            listener.close();
        }
    }

    @Test
    public void testCloseClosesUnderlyingServerSocket() throws IOException {
        ServerSocket serverSocket = new ServerSocket(0);
        assertFalse("ServerSocket should initially be open", serverSocket.isClosed());

        TestServerSocketListener listener = new TestServerSocketListener(serverSocket);
        listener.close();

        assertTrue("ServerSocket must be closed after listener.close()", serverSocket.isClosed());
    }

    @Test(expected = IOException.class)
    public void testAcceptClientThrowsAfterClose() throws Exception {
        ServerSocket serverSocket = new ServerSocket(0);
        TestServerSocketListener listener = new TestServerSocketListener(serverSocket);
        listener.close(); // close before accepting

        // Attempt to accept – should throw because the underlying ServerSocket is closed.
        listener.acceptClient();
    }

    @Test
    public void testAcceptClientHandlesInterruptedExceptionPath() throws Exception {
        // The abstract contract of ServerListener.acceptClient declares InterruptedException,
        // but ServerSocketListener never throws it. This test simply ensures the method
        // signature compatibility by calling it and verifying normal operation.
        try (ServerSocket serverSocket = new ServerSocket(0)) {
            TestServerSocketListener listener = new TestServerSocketListener(serverSocket);

            Future<Socket> clientFuture = Executors.newSingleThreadExecutor().submit(() -> {
                Socket s = new Socket();
                s.connect(serverSocket.getLocalSocketAddress());
                return s;
            });

            // No InterruptedException expected – just ensure the call completes.
            DummyClient client = listener.acceptClient();
            assertNotNull("Client must not be null", client);
            client.close();
            clientFuture.get().close();
            listener.close();
        }
    }
}
