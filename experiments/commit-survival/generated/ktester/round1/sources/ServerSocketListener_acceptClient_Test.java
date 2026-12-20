package ch.qos.logback.core.net.server;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Method;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiFunction;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ServerSocketListener_acceptClient_Test {

    private ServerSocket serverSocket;

    private ServerSocketListener<RemoteClient> listener;

    /**
     * Concrete listener that creates a {@link RemoteClient}.
     */
    private static class InstrumentedServerSocketListener extends ServerSocketListener<RemoteClient> {

        InstrumentedServerSocketListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        @Override
        protected RemoteClient createClient(String id, Socket socket) throws IOException {
            // The id is not used by this test – we simply wrap the socket.
            return new RemoteClient(socket);
        }
    }

    /**
     * Minimal {@link Client} implementation used by the listener.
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
                // Ignored for test simplicity.
            }
        }

        /**
         * {@link Client} extends {@link Runnable}, so we provide a no‑op
         * implementation. The listener never invokes {@code run()} on the
         * client in these tests.
         */
        @Override
        public void run() {
            // No operation required for the test.
        }
    }

    /**
     * Simple client that connects to the server and stays alive until closed.
     */
    private static class RunnableClient implements Client, Runnable {

        private final InetAddress address;

        private final int port;

        private boolean connected;

        private boolean closed;

        RunnableClient(InetAddress address, int port) {
            this.address = address;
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
            try (Socket socket = new Socket(address, port)) {
                synchronized (this) {
                    setConnected(true);
                    notifyAll();
                    // Keep the socket open until the test asks us to close.
                    while (!closed && !Thread.currentThread().isInterrupted()) {
                        try {
                            wait();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }
                }
            } catch (IOException e) {
                // For the purpose of this test we simply print the stack trace.
                e.printStackTrace(System.err);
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
     * Functional interface that allows {@link IOException} to be thrown when
     * creating a client. This is needed because the {@code createClient}
     * method in {@link ServerSocketListener} declares {@code throws IOException}.
     */
    @FunctionalInterface
    private interface ClientFactory {

        Client create(String id, Socket socket) throws IOException;
    }

    /**
     * Test‑specific subclass that delegates {@code createClient} to a supplied
     * {@link ClientFactory}. This allows each test to control the behaviour of
     * {@code createClient} without creating a new concrete class each time.
     */
    private static class TestListener extends ServerSocketListener<Client> {

        private final ClientFactory clientFactory;

        TestListener(ServerSocket serverSocket, ClientFactory clientFactory) {
            super(serverSocket);
            this.clientFactory = clientFactory;
        }

        @Override
        protected Client createClient(String id, Socket socket) throws IOException {
            return clientFactory.create(id, socket);
        }
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Bind to an arbitrary free port for the integration‑style test.
        serverSocket = new ServerSocket(0);
        assertNotNull(serverSocket, "ServerSocket should have been created");
        // Concrete listener that knows how to build a RemoteClient.
        listener = new InstrumentedServerSocketListener(serverSocket);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Close the listener (which in turn closes the underlying ServerSocket)
        if (listener != null) {
            listener.close();
        }
        // Defensive close in case the listener didn't close the socket.
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
    }

    @Test
    void testAcceptClient() throws Exception {
        // -----------------------------------------------------------------
        // GIVEN – a client that connects to the server socket
        // -----------------------------------------------------------------
        RunnableClient clientTask = new RunnableClient(InetAddress.getLocalHost(), serverSocket.getLocalPort());
        Thread clientThread = new Thread(clientTask);
        clientThread.start();
        // Wait until the client reports that it has successfully connected.
        synchronized (clientTask) {
            int retries = 200;
            while (retries-- > 0 && !clientTask.isConnected()) {
                clientTask.wait(10);
            }
        }
        assertTrue(clientTask.isConnected(), "The client should have connected to the server socket");
        // -----------------------------------------------------------------
        // WHEN – the listener accepts the incoming connection
        // -----------------------------------------------------------------
        // Set a reasonable timeout so the test fails fast if something goes wrong.
        serverSocket.setSoTimeout(5000);
        RemoteClient acceptedClient = listener.acceptClient();
        // -----------------------------------------------------------------
        // THEN – a non‑null client instance is returned and can be closed
        // -----------------------------------------------------------------
        assertNotNull(acceptedClient, "acceptClient() should return a non‑null client");
        acceptedClient.close();
        // Clean up the client side.
        clientTask.close();
        clientThread.join(1000);
    }

    @Test
    void testAcceptClient_Integration() throws Exception {
        // -----------------------------------------------------------------
        // GIVEN – a client that connects to the server socket
        // -----------------------------------------------------------------
        RunnableClient clientTask = new RunnableClient(InetAddress.getLocalHost(), serverSocket.getLocalPort());
        Thread clientThread = new Thread(clientTask);
        clientThread.start();
        // Wait until the client reports that it has successfully connected.
        synchronized (clientTask) {
            int retries = 200;
            while (retries-- > 0 && !clientTask.isConnected()) {
                clientTask.wait(10);
            }
        }
        assertTrue(clientTask.isConnected(), "The client should have connected to the server socket");
        // -----------------------------------------------------------------
        // WHEN – the listener accepts the incoming connection
        // -----------------------------------------------------------------
        serverSocket.setSoTimeout(5000);
        RemoteClient acceptedClient = listener.acceptClient();
        // -----------------------------------------------------------------
        // THEN – a non‑null client instance is returned and can be closed
        // -----------------------------------------------------------------
        assertNotNull(acceptedClient, "acceptClient() should return a non‑null client");
        acceptedClient.close();
        // Clean up the client side.
        clientTask.close();
        clientThread.join(1000);
    }

    @Test
    void testAcceptClient_InvokesCreateClientWithCorrectId() throws Exception {
        // -----------------------------------------------------------------
        // GIVEN – a mocked ServerSocket that returns a Socket with a known
        //         remote address.
        // -----------------------------------------------------------------
        ServerSocket mockServerSocket = mock(ServerSocket.class);
        Socket mockSocket = mock(Socket.class);
        SocketAddress remoteAddr = new InetSocketAddress("127.0.0.1", 12345);
        when(mockServerSocket.accept()).thenReturn(mockSocket);
        when(mockSocket.getRemoteSocketAddress()).thenReturn(remoteAddr);
        // Capture the id passed to createClient.
        AtomicReference<String> capturedId = new AtomicReference<>();
        TestListener testListener = new TestListener(mockServerSocket, (id, socket) -> {
            capturedId.set(id);
            // Return a dummy client.
            return mock(Client.class);
        });
        // -----------------------------------------------------------------
        // WHEN – acceptClient() is invoked
        // -----------------------------------------------------------------
        testListener.acceptClient();
        // -----------------------------------------------------------------
        // THEN – the id equals the value produced by the private
        //        socketAddressToString method.
        // -----------------------------------------------------------------
        Method m = ServerSocketListener.class.getDeclaredMethod("socketAddressToString", SocketAddress.class);
        m.setAccessible(true);
        String expectedId = (String) m.invoke(testListener, remoteAddr);
        assertEquals(expectedId, capturedId.get(), "createClient should receive the id produced by socketAddressToString");
    }

    @Test
    void testAcceptClient_ServerSocketAcceptThrowsIOException() throws Exception {
        ServerSocket mockServerSocket = mock(ServerSocket.class);
        when(mockServerSocket.accept()).thenThrow(new IOException("boom"));
        TestListener testListener = new TestListener(mockServerSocket, (id, socket) -> mock(Client.class));
        IOException ex = assertThrows(IOException.class, testListener::acceptClient, "IOException from ServerSocket.accept() must be propagated");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void testAcceptClient_RemoteAddressIsNull() throws Exception {
        ServerSocket mockServerSocket = mock(ServerSocket.class);
        Socket mockSocket = mock(Socket.class);
        when(mockServerSocket.accept()).thenReturn(mockSocket);
        when(mockSocket.getRemoteSocketAddress()).thenReturn(null);
        AtomicReference<String> capturedId = new AtomicReference<>();
        TestListener testListener = new TestListener(mockServerSocket, (id, socket) -> {
            capturedId.set(id);
            return mock(Client.class);
        });
        testListener.acceptClient();
        // Expected id when address is null.
        Method m = ServerSocketListener.class.getDeclaredMethod("socketAddressToString", SocketAddress.class);
        m.setAccessible(true);
        String expectedId = (String) m.invoke(testListener, (Object) null);
        assertEquals(expectedId, capturedId.get(), "When remote address is null the id should be the result of socketAddressToString(null)");
    }

    @Test
    void testAcceptClient_CreateClientThrowsIOException() throws Exception {
        ServerSocket mockServerSocket = mock(ServerSocket.class);
        Socket mockSocket = mock(Socket.class);
        SocketAddress remoteAddr = new InetSocketAddress("127.0.0.1", 11111);
        when(mockServerSocket.accept()).thenReturn(mockSocket);
        when(mockSocket.getRemoteSocketAddress()).thenReturn(remoteAddr);
        TestListener testListener = new TestListener(mockServerSocket, (id, socket) -> {
            throw new IOException("createClient failure");
        });
        IOException ex = assertThrows(IOException.class, testListener::acceptClient, "IOException from createClient must be propagated");
        assertEquals("createClient failure", ex.getMessage());
    }

    @Test
    void testAcceptClient_IdFormattingIPv4() throws Exception {
        ServerSocket mockServerSocket = mock(ServerSocket.class);
        Socket mockSocket = mock(Socket.class);
        InetSocketAddress ipv4Addr = new InetSocketAddress("127.0.0.1", 12345);
        when(mockServerSocket.accept()).thenReturn(mockSocket);
        when(mockSocket.getRemoteSocketAddress()).thenReturn(ipv4Addr);
        AtomicReference<String> capturedId = new AtomicReference<>();
        TestListener testListener = new TestListener(mockServerSocket, (id, socket) -> {
            capturedId.set(id);
            return mock(Client.class);
        });
        testListener.acceptClient();
        // Compute expected id via the private helper.
        Method m = ServerSocketListener.class.getDeclaredMethod("socketAddressToString", SocketAddress.class);
        m.setAccessible(true);
        String expectedId = (String) m.invoke(testListener, ipv4Addr);
        assertEquals(expectedId, capturedId.get(), "IPv4 address formatting should match socketAddressToString output");
    }

    @Test
    void testAcceptClient_IdFormattingIPv6() throws Exception {
        ServerSocket mockServerSocket = mock(ServerSocket.class);
        Socket mockSocket = mock(Socket.class);
        InetSocketAddress ipv6Addr = new InetSocketAddress("::1", 54321);
        when(mockServerSocket.accept()).thenReturn(mockSocket);
        when(mockSocket.getRemoteSocketAddress()).thenReturn(ipv6Addr);
        AtomicReference<String> capturedId = new AtomicReference<>();
        TestListener testListener = new TestListener(mockServerSocket, (id, socket) -> {
            capturedId.set(id);
            return mock(Client.class);
        });
        testListener.acceptClient();
        Method m = ServerSocketListener.class.getDeclaredMethod("socketAddressToString", SocketAddress.class);
        m.setAccessible(true);
        String expectedId = (String) m.invoke(testListener, ipv6Addr);
        assertEquals(expectedId, capturedId.get(), "IPv6 address formatting should match socketAddressToString output");
    }

    @Test
    void testAcceptClient_CreateClientReturnsNull() throws Exception {
        ServerSocket mockServerSocket = mock(ServerSocket.class);
        Socket mockSocket = mock(Socket.class);
        when(mockServerSocket.accept()).thenReturn(mockSocket);
        when(mockSocket.getRemoteSocketAddress()).thenReturn(new InetSocketAddress("127.0.0.1", 9999));
        TestListener testListener = new TestListener(mockServerSocket, (id, socket) -> null);
        assertNull(testListener.acceptClient(), "When createClient returns null, acceptClient should propagate null");
    }

    @Test
    void testAcceptClient_CreateClientThrowsUnchecked() throws Exception {
        ServerSocket mockServerSocket = mock(ServerSocket.class);
        Socket mockSocket = mock(Socket.class);
        when(mockServerSocket.accept()).thenReturn(mockSocket);
        when(mockSocket.getRemoteSocketAddress()).thenReturn(new InetSocketAddress("127.0.0.1", 8888));
        TestListener testListener = new TestListener(mockServerSocket, (id, socket) -> {
            throw new IllegalStateException("unchecked");
        });
        IllegalStateException ex = assertThrows(IllegalStateException.class, testListener::acceptClient, "Unchecked exception from createClient must be propagated");
        assertEquals("unchecked", ex.getMessage());
    }

    @Test
    void testAcceptClient_ServerSocketAcceptThrowsUnchecked() throws Exception {
        ServerSocket mockServerSocket = mock(ServerSocket.class);
        when(mockServerSocket.accept()).thenThrow(new IllegalArgumentException("bad arg"));
        TestListener testListener = new TestListener(mockServerSocket, (id, socket) -> mock(Client.class));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, testListener::acceptClient, "Unchecked exception from ServerSocket.accept() must be propagated");
        assertEquals("bad arg", ex.getMessage());
    }

    @Test
    void testAcceptClient_MultipleSequentialCalls() throws Exception {
        ServerSocket mockServerSocket = mock(ServerSocket.class);
        Socket socket1 = mock(Socket.class);
        Socket socket2 = mock(Socket.class);
        InetSocketAddress addr1 = new InetSocketAddress("127.0.0.1", 1111);
        InetSocketAddress addr2 = new InetSocketAddress("127.0.0.1", 2222);
        when(mockServerSocket.accept()).thenReturn(socket1, socket2);
        when(socket1.getRemoteSocketAddress()).thenReturn(addr1);
        when(socket2.getRemoteSocketAddress()).thenReturn(addr2);
        // Two distinct client objects.
        Client client1 = mock(Client.class);
        Client client2 = mock(Client.class);
        TestListener testListener = new TestListener(mockServerSocket, (id, socket) -> {
            if (socket == socket1)
                return client1;
            if (socket == socket2)
                return client2;
            return null;
        });
        Client result1 = testListener.acceptClient();
        Client result2 = testListener.acceptClient();
        assertSame(client1, result1, "First acceptClient() should return the first client");
        assertSame(client2, result2, "Second acceptClient() should return the second client");
    }

    @Test
    void testAcceptClient_NullServerSocket() throws Exception {
        // Directly instantiate the abstract class with a null ServerSocket.
        TestListener testListener = new TestListener(null, (id, socket) -> mock(Client.class));
        assertThrows(NullPointerException.class, testListener::acceptClient, "Calling acceptClient() with a null ServerSocket should NPE");
    }

    @Test
    void testAcceptClient_ServerSocketReturnsNullSocket() throws Exception {
        ServerSocket mockServerSocket = mock(ServerSocket.class);
        // simulate null socket
        when(mockServerSocket.accept()).thenReturn(null);
        TestListener testListener = new TestListener(mockServerSocket, (id, socket) -> mock(Client.class));
        assertThrows(NullPointerException.class, testListener::acceptClient, "If ServerSocket.accept() returns null, a NPE is expected");
    }

    @Test
    void testAcceptClient_SocketAddressToStringThrowsUnchecked() throws Exception {
        ServerSocket mockServerSocket = mock(ServerSocket.class);
        Socket mockSocket = mock(Socket.class);
        // Custom SocketAddress whose toString throws.
        SocketAddress badAddress = new SocketAddress() {

            @Override
            public String toString() {
                throw new IllegalArgumentException("bad address");
            }
        };
        when(mockServerSocket.accept()).thenReturn(mockSocket);
        when(mockSocket.getRemoteSocketAddress()).thenReturn(badAddress);
        TestListener testListener = new TestListener(mockServerSocket, (id, socket) -> mock(Client.class));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, testListener::acceptClient, "Unchecked exception from socketAddressToString must propagate");
        assertEquals("bad address", ex.getMessage());
    }
}
