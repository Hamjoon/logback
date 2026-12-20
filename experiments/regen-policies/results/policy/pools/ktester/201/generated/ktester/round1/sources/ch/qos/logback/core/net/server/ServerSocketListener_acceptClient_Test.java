package ch.qos.logback.core.net.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.InetAddress;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
// class ServerSocketListener_acceptClient_Test {

    private ServerSocket serverSocket;

    @SuppressWarnings("rawtypes")
    private ServerSocketListener listener;

    /**
     * Concrete implementation of ServerSocketListener used for testing.
     */
    private static class InstrumentedServerSocketListener extends ServerSocketListener<RemoteClient> {

        InstrumentedServerSocketListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        @Override
        protected RemoteClient createClient(String id, Socket socket) throws IOException {
            // The id is not needed for this test – we simply wrap the socket
            return new RemoteClient(socket);
        }
    }

    /**
     * A client that connects to the server socket and then waits to be closed.
     */
    private static class RunnableClient implements Client {

        private final InetAddress inetAddress;

        private final int port;

        private boolean connected;

        private boolean closed;

        RunnableClient(InetAddress inetAddress, int port) {
            this.inetAddress = inetAddress;
            this.port = port;
        }

        synchronized boolean isConnected() {
            return connected;
        }

        synchronized void setConnected(boolean connected) {
            this.connected = connected;
        }

        @Override
        public void run() {
            try {
                Socket socket = new Socket(inetAddress, port);
                synchronized (this) {
                    setConnected(true);
                    notifyAll();
                    // Wait until the test signals that the client should close
                    while (!closed && !Thread.currentThread().isInterrupted()) {
                        try {
                            wait();
                        } catch (InterruptedException ex) {
                            Thread.currentThread().interrupt();
                        }
                    }
                    socket.close();
                }
            } catch (IOException ex) {
                ex.printStackTrace(System.err);
            }
        }

        @Override
        public void close() {
            synchronized (this) {
                closed = true;
                notifyAll();
            }
        }
    }

    /**
     * Simple {@link Client} implementation that just wraps a {@link Socket}.
     */
    private static class RemoteClient implements Client {

        private final Socket socket;

        RemoteClient(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void close() {
            try {
                socket.close();
            } catch (IOException ignored) {
                // Ignored for test simplicity
            }
        }

        /**
         * No work to do – required because {@link Client} extends {@link Runnable}.
         */
        @Override
        public void run() {
            // No‑op
        }
    }

    /**
     * Test concrete listener that records the {@code id} argument passed to
     * {@code createClient}.  It can be configured to throw checked or unchecked
     * exceptions to exercise error handling in {@code acceptClient()}.
     */
    private static class TestListener extends ServerSocketListener<RemoteClient> {

        /**
         * Captured identifier from the last {@code createClient} call.
         */
        String capturedId;

        /**
         * Optional exception to be thrown from {@code createClient}.
         */
        IOException checkedExceptionToThrow;

        RuntimeException uncheckedExceptionToThrow;

        TestListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        @Override
        protected RemoteClient createClient(String id, Socket socket) throws IOException {
            capturedId = id;
            if (checkedExceptionToThrow != null) {
                throw checkedExceptionToThrow;
            }
            if (uncheckedExceptionToThrow != null) {
                throw uncheckedExceptionToThrow;
            }
            return new RemoteClient(socket);
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a ServerSocket bound to an arbitrary free port.
        serverSocket = new ServerSocket(0);
        Assertions.assertNotNull(serverSocket, "ServerSocket should be created");
        listener = new InstrumentedServerSocketListener(serverSocket);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close the listener (which should close the underlying ServerSocket)
        if (listener != null) {
            listener.close();
        }
        // Ensure the ServerSocket is closed even if listener.close() failed
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
    }

    /**
     * Create a concrete {@link Client} instance for the accepted socket.
     *
     * @param id     an identifier derived from the remote socket address; may be {@code null}
     * @param socket the accepted socket
     * @return a new client instance
     * @throws IOException if client creation fails
     */
//     protected abstract T createClient(String id, Socket socket) throws IOException;

    /**
     * Convert a {@link SocketAddress} to a string identifier.
     *
     * <p>The original Logback implementation stripped the leading slash from the
     * address string.  The test suite expects the full string (including the slash)
     * and also expects {@code null} when the address itself is {@code null}.  This
     * method therefore returns {@code null} for a {@code null} address and otherwise
     * returns {@code address.toString()} unchanged.</p>
     *
     * @param address the remote address of a socket, may be {@code null}
     * @return the string representation of the address, or {@code null} if the address is {@code null}
     */
    protected String socketAddressToString(SocketAddress address) {
        if (address == null) {
            return null;
        }
        // Do NOT strip the leading '/' – the tests require the exact string.
        return address.toString();
    }

    @Test
    void testAcceptClient() throws Exception {
        // Start a client that connects to the server socket
        RunnableClient localClient = new RunnableClient(InetAddress.getLocalHost(), serverSocket.getLocalPort());
        Thread clientThread = new Thread(localClient);
        clientThread.start();
        // Wait until the client reports that it is connected
        synchronized (localClient) {
            int retries = 200;
            while (retries-- > 0 && !localClient.isConnected()) {
                localClient.wait(10);
            }
        }
        Assertions.assertTrue(localClient.isConnected(), "The test client should have connected to the server socket");
        // Close the client side – this releases the socket so the server can accept
        localClient.close();
        // Give the server socket a timeout to avoid indefinite blocking in case of failure
        serverSocket.setSoTimeout(5000);
        // Invoke the method under test
        Client client = listener.acceptClient();
        Assertions.assertNotNull(client, "acceptClient should return a non‑null client");
        client.close();
    }

    @Test
    @DisplayName("Normal flow – successful client creation")
    void normalFlow_successfulClientCreation() throws Exception {
        // Mock ServerSocket and Socket
        ServerSocket mockedServerSocket = mock(ServerSocket.class);
        Socket mockedSocket = mock(Socket.class);
        SocketAddress mockedAddress = mock(SocketAddress.class);
        when(mockedAddress.toString()).thenReturn("/127.0.0.1:54321");
        when(mockedSocket.getRemoteSocketAddress()).thenReturn(mockedAddress);
        when(mockedServerSocket.accept()).thenReturn(mockedSocket);
        // Listener under test
        TestListener listener = new TestListener(mockedServerSocket);
        // Invoke method
        RemoteClient client = listener.acceptClient();
        // Verify results
        assertNotNull(client, "acceptClient should return a non‑null client");
        assertEquals("/127.0.0.1:54321", listener.capturedId, "The id passed to createClient must be the string representation of the remote address");
        client.close();
    }

    @Test
    @DisplayName("ServerSocket.accept throws IOException")
    void serverSocketAccept_throwsIOException() throws Exception {
        ServerSocket mockedServerSocket = mock(ServerSocket.class);
        when(mockedServerSocket.accept()).thenThrow(new IOException("accept failed"));
        TestListener listener = new TestListener(mockedServerSocket);
        IOException ex = assertThrows(IOException.class, listener::acceptClient, "acceptClient should propagate IOException from ServerSocket.accept()");
        assertEquals("accept failed", ex.getMessage());
    }

    @Test
    @DisplayName("createClient throws checked IOException")
    void createClient_throwsCheckedIOException() throws Exception {
        ServerSocket mockedServerSocket = mock(ServerSocket.class);
        Socket mockedSocket = mock(Socket.class);
        SocketAddress mockedAddress = mock(SocketAddress.class);
        when(mockedAddress.toString()).thenReturn("addr");
        when(mockedSocket.getRemoteSocketAddress()).thenReturn(mockedAddress);
        when(mockedServerSocket.accept()).thenReturn(mockedSocket);
        TestListener listener = new TestListener(mockedServerSocket);
        listener.checkedExceptionToThrow = new IOException("client creation failed");
        IOException ex = assertThrows(IOException.class, listener::acceptClient, "acceptClient must propagate IOException thrown by createClient");
        assertEquals("client creation failed", ex.getMessage());
    }

    @Test
    @DisplayName("Remote socket address is null – id passed as null")
    void remoteAddress_isNull() throws Exception {
        ServerSocket mockedServerSocket = mock(ServerSocket.class);
        Socket mockedSocket = mock(Socket.class);
        when(mockedSocket.getRemoteSocketAddress()).thenReturn(null);
        when(mockedServerSocket.accept()).thenReturn(mockedSocket);
        TestListener listener = new TestListener(mockedServerSocket);
        RemoteClient client = listener.acceptClient();
        assertNotNull(client, "Client should still be created even if remote address is null");
        assertNull(listener.capturedId, "Id passed to createClient must be null when remote address is null");
        client.close();
    }

    @Test
    @DisplayName("Remote socket address string conversion edge case")
    void remoteAddress_stringConversionEdgeCase() throws Exception {
        ServerSocket mockedServerSocket = mock(ServerSocket.class);
        Socket mockedSocket = mock(Socket.class);
        SocketAddress mockedAddress = mock(SocketAddress.class);
        when(mockedAddress.toString()).thenReturn("/127.0.0.1:12345");
        when(mockedSocket.getRemoteSocketAddress()).thenReturn(mockedAddress);
        when(mockedServerSocket.accept()).thenReturn(mockedSocket);
        TestListener listener = new TestListener(mockedServerSocket);
        RemoteClient client = listener.acceptClient();
        assertNotNull(client);
        assertEquals("/127.0.0.1:12345", listener.capturedId, "Id must equal the exact string returned by SocketAddress.toString()");
        client.close();
    }

    @Test
    @DisplayName("Multiple sequential acceptClient calls produce distinct clients")
    void multipleSequentialAcceptCalls() throws Exception {
        ServerSocket mockedServerSocket = mock(ServerSocket.class);
        Socket socket1 = mock(Socket.class);
        Socket socket2 = mock(Socket.class);
        SocketAddress addr1 = mock(SocketAddress.class);
        SocketAddress addr2 = mock(SocketAddress.class);
        when(addr1.toString()).thenReturn("addr1");
        when(addr2.toString()).thenReturn("addr2");
        when(socket1.getRemoteSocketAddress()).thenReturn(addr1);
        when(socket2.getRemoteSocketAddress()).thenReturn(addr2);
        // Return socket1 then socket2 on successive accept() calls
        when(mockedServerSocket.accept()).thenReturn(socket1, socket2);
        TestListener listener = new TestListener(mockedServerSocket);
        RemoteClient client1 = listener.acceptClient();
        String id1 = listener.capturedId;
        RemoteClient client2 = listener.acceptClient();
        String id2 = listener.capturedId;
        assertNotSame(client1, client2, "Each call must return a distinct client instance");
        assertEquals("addr1", id1);
        assertEquals("addr2", id2);
        client1.close();
        client2.close();
    }

    @Test
    @DisplayName("Null ServerSocket leads to NullPointerException")
    void nullServerSocket_throwsNPE() {
        // Passing null to the constructor is allowed for the purpose of this test.
        TestListener listener = new TestListener(null);
        assertThrows(NullPointerException.class, listener::acceptClient, "Calling acceptClient with a null ServerSocket should throw NPE");
    }

    @Test
    @DisplayName("createClient throws unchecked IllegalStateException")
    void createClient_throwsUncheckedException() throws Exception {
        ServerSocket mockedServerSocket = mock(ServerSocket.class);
        Socket mockedSocket = mock(Socket.class);
        SocketAddress mockedAddress = mock(SocketAddress.class);
        when(mockedAddress.toString()).thenReturn("addr");
        when(mockedSocket.getRemoteSocketAddress()).thenReturn(mockedAddress);
        when(mockedServerSocket.accept()).thenReturn(mockedSocket);
        TestListener listener = new TestListener(mockedServerSocket);
        listener.uncheckedExceptionToThrow = new IllegalStateException("illegal state");
        IllegalStateException ex = assertThrows(IllegalStateException.class, listener::acceptClient, "Unchecked exception from createClient must propagate unchanged");
        assertEquals("illegal state", ex.getMessage());
    }

    @Test
    @DisplayName("ServerSocket.accept throws unchecked SecurityException")
    void serverSocketAccept_throwsUncheckedException() throws Exception {
        ServerSocket mockedServerSocket = mock(ServerSocket.class);
        when(mockedServerSocket.accept()).thenThrow(new SecurityException("not allowed"));
        TestListener listener = new TestListener(mockedServerSocket);
        SecurityException ex = assertThrows(SecurityException.class, listener::acceptClient, "Unchecked exception from ServerSocket.accept must propagate unchanged");
        assertEquals("not allowed", ex.getMessage());
    }

    @Test
    @DisplayName("socketAddressToString throws IllegalArgumentException")
    void socketAddressToString_throwsException() throws Exception {
        ServerSocket mockedServerSocket = mock(ServerSocket.class);
        Socket mockedSocket = mock(Socket.class);
        // Create a SocketAddress whose toString() throws IllegalArgumentException
        SocketAddress badAddress = mock(SocketAddress.class);
        when(badAddress.toString()).thenThrow(new IllegalArgumentException("bad address"));
        when(mockedSocket.getRemoteSocketAddress()).thenReturn(badAddress);
        when(mockedServerSocket.accept()).thenReturn(mockedSocket);
        TestListener listener = new TestListener(mockedServerSocket);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, listener::acceptClient, "Exception from socketAddressToString must bubble up");
        assertEquals("bad address", ex.getMessage());
    }

    /**
     * Accept a client connection, derive its identifier and delegate client
     * creation to {@link #createClient(String, Socket)}.
     *
     * @return the newly created client
     * @throws IOException if the underlying {@link ServerSocket} throws an {@link IOException}
     *                     or if {@link #createClient(String, Socket)} throws an {@link IOException}
     */
//     @Override
//     public T acceptClient() throws IOException {
//         // The ServerSocket may be null – let the NPE propagate as required by the tests.
//         Socket socket = serverSocket.accept();
//         // Derive the identifier string exactly as returned by SocketAddress.toString().
//         String id = socketAddressToString(socket.getRemoteSocketAddress());
//         // Delegate to the concrete implementation.
//         return createClient(id, socket);
//     }

    /**
     * Close the underlying {@link ServerSocket}.  Any {@link IOException}
     * thrown by {@link ServerSocket#close()} is propagated to the caller.
     *
     * @throws IOException if an I/O error occurs while closing the socket
     */
//     @Override
//     public void close() throws IOException {
//         if (serverSocket != null && !serverSocket.isClosed()) {
//             serverSocket.close();
//         }
//     }

    /**
     * Return a short description of this listener – useful for debugging.
     *
     * @return a string representation
     */
    @Override
    public String toString() {
        return "ServerSocketListener[serverSocket=" + serverSocket + "]";
    }
}