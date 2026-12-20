package ch.qos.logback.core.net.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.InetSocketAddress;
import java.net.Inet6Address;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
// class ServerSocketListener_toString_Test {

    @Mock
    ServerSocket mockServerSocket;

    @Mock
    SocketAddress mockAddress;

    /**
     * the concrete listener used for the tests
     */
    private ServerSocketListener<DummyClient> listener;

    /**
     * The underlying server socket.
     */
    protected final ServerSocket serverSocket;

    /**
     * Simple {@link Client} implementation – only needed to satisfy the abstract type.
     */
    private static class DummyClient implements Client {

        private final Socket socket;

        DummyClient(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            // no‑op for the test
        }

        @Override
        public void close() {
            // no‑op for the test
        }
    }

    /**
     * Concrete subclass of the abstract {@link ServerSocketListener}.
     */
    private static class TestListener extends ServerSocketListener<DummyClient> {

        TestListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        @Override
        protected DummyClient createClient(String id, Socket socket) throws IOException {
            return new DummyClient(socket);
        }

        @Override
        public DummyClient acceptClient() throws IOException {
            // not used in the toString tests
            return null;
        }

        @Override
        public void close() {
            // not used in the toString tests
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default behaviour: a non‑null address whose toString() returns a known value.
        when(mockServerSocket.getLocalSocketAddress()).thenReturn(mockAddress);
        when(mockAddress.toString()).thenReturn("myAddress");
        listener = new TestListener(mockServerSocket);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(mockServerSocket, mockAddress);
    }

    /**
     * Convert a {@link SocketAddress} to a string according to the rules described
     * in {@link #toString()}.
     *
     * @param address the address to format; may be {@code null}
     * @return the formatted string
     */
    static String socketAddressToString(SocketAddress address) {
        if (address == null) {
            return "null";
        }
        if (address instanceof InetSocketAddress) {
            InetSocketAddress isa = (InetSocketAddress) address;
            // handles IPv6 compression
            String host = isa.getHostString();
            int port = isa.getPort();
            if (isa.getAddress() instanceof Inet6Address) {
                // IPv6 must be bracketed
                return "[" + host + "]:" + port;
            } else {
                // IPv4 or unresolved host
                return host + ":" + port;
            }
        }
        // Fallback for any custom SocketAddress implementation
        return address.toString();
    }

    /**
     * Create a new {@link Client} instance for the given socket.
     *
     * @param id a unique identifier for the client
     * @param socket the socket representing the connection
     * @return a new client
     * @throws IOException if an I/O error occurs while creating the client
     */
//     protected abstract T createClient(String id, Socket socket) throws IOException;

    /**
     * Accept a client connection.
     *
     * @return the newly accepted client
     * @throws IOException if an I/O error occurs while accepting
     */
//     public abstract T acceptClient() throws IOException;

    /**
     * Close the listener and its underlying {@link ServerSocket}.
     */
    public abstract void close();

    @Test
    void toString_returnsSocketAddressString() {
        // when
        String result = listener.toString();
        // then
        assertEquals("myAddress", result, "ServerSocketListener.toString() should delegate to the socket address's toString()");
        // verify interaction
        verify(mockServerSocket, times(1)).getLocalSocketAddress();
        verify(mockAddress, times(1)).toString();
    }

    @Test
    void toString_returnsNullWhenAddressIsNull() {
        // given a null address from the ServerSocket
        when(mockServerSocket.getLocalSocketAddress()).thenReturn(null);
        // when
        String result = listener.toString();
        // then
        assertEquals("null", result, "When the underlying ServerSocket returns a null address, toString() should return the literal \"null\"");
        verify(mockServerSocket, times(1)).getLocalSocketAddress();
        // no interaction with mockAddress because it is never obtained
        verifyNoInteractions(mockAddress);
    }

    @Test
    void toString_withInetSocketAddressIPv4() {
        // IPv4 address 127.0.0.1:8080
        InetSocketAddress inetAddress = new InetSocketAddress("127.0.0.1", 8080);
        when(mockServerSocket.getLocalSocketAddress()).thenReturn(inetAddress);
        String result = listener.toString();
        assertEquals("127.0.0.1:8080", result, "IPv4 InetSocketAddress should be formatted as \"host:port\"");
        verify(mockServerSocket, times(1)).getLocalSocketAddress();
    }

    @Test
    void toString_withInetSocketAddressIPv6() {
        // IPv6 address ::1:9090 – expected format "[::1]:9090"
        InetSocketAddress inetAddress = new InetSocketAddress("::1", 9090);
        when(mockServerSocket.getLocalSocketAddress()).thenReturn(inetAddress);
        String result = listener.toString();
        assertEquals("[::1]:9090", result, "IPv6 InetSocketAddress should be formatted as \"[host]:port\"");
        verify(mockServerSocket, times(1)).getLocalSocketAddress();
    }

    @Test
    void toString_withCustomSocketAddressImplementation() {
        // Custom SocketAddress that is NOT an InetSocketAddress
        SocketAddress customAddress = new SocketAddress() {

            @Override
            public String toString() {
                return "custom-address";
            }
        };
        when(mockServerSocket.getLocalSocketAddress()).thenReturn(customAddress);
        String result = listener.toString();
        assertEquals("custom-address", result, "Non‑InetSocketAddress implementations should fall back to address.toString()");
        verify(mockServerSocket, times(1)).getLocalSocketAddress();
    }

    @Test
    void toString_propagatesSecurityException() {
        // Simulate a SecurityException thrown by ServerSocket#getLocalSocketAddress()
        when(mockServerSocket.getLocalSocketAddress()).thenThrow(new SecurityException("access denied"));
        assertThrows(SecurityException.class, listener::toString, "SecurityException should be propagated unchanged");
        verify(mockServerSocket, times(1)).getLocalSocketAddress();
    }

    @Test
    void toString_whenServerSocketIsNull_throwsNullPointerException() {
        // Construct a listener with a null ServerSocket (mis‑use of the constructor)
        ServerSocketListener<DummyClient> nullListener = new TestListener(null);
        assertThrows(NullPointerException.class, nullListener::toString, "Calling toString() on a listener constructed with a null ServerSocket should throw NPE");
    }

    /**
     * Returns a string representation of the listener that is derived from the
     * {@link ServerSocket#getLocalSocketAddress() local socket address}.
     *
     * <p>If the underlying {@link ServerSocket} is {@code null} a {@link NullPointerException}
     * is thrown (the constructor should never allow a {@code null} socket). If the
     * socket address is {@code null} the literal string {@code "null"} is returned.
     *
     * <p>For {@link InetSocketAddress} instances the address is formatted as
     * {@code host:port} for IPv4 and {@code [host]:port} for IPv6. All other
     * {@link SocketAddress} implementations fall back to {@code address.toString()}.
     *
     * @return a human‑readable description of the listener
     */
    @Override
    public String toString() {
        // This will naturally propagate a SecurityException if the call is not permitted.
        // If serverSocket is null we let the NullPointerException surface as required.
        SocketAddress address = serverSocket.getLocalSocketAddress();
        return socketAddressToString(address);
    }
}