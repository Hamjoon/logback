package ch.qos.logback.core.net.server;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.net.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ServerSocketListener_toString_Test {

    @Mock
    ServerSocket // mocked ServerSocket
    mockServerSocket;

    // instance under test
//     private ServerSocketListener<Object> listener;

    // address returned by the mock
    private SocketAddress fakeAddress;

    /**
     * Minimal concrete subclass of {@link ServerSocketListener} required for testing.
     * The {@code createClient} method is never invoked in the {@code toString()} test,
     * so it can safely return {@code null}.
     */
    private static class DummyListener extends ServerSocketListener<Client> {

        DummyListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        @Override
        protected Client createClient(String id, java.net.Socket socket) {
            // Not needed for the toString test
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Prepare a deterministic address that the mock ServerSocket will return
        fakeAddress = new InetSocketAddress("127.0.0.1", 12345);
        when(mockServerSocket.getLocalSocketAddress()).thenReturn(fakeAddress);
        // Create a concrete (minimal) implementation of the abstract class.
//         listener = new DummyListener(mockServerSocket);
    }

    private static Stream<Arguments> provideHappyPathAddresses() {
        return Stream.of(Arguments.of(new InetSocketAddress("127.0.0.1", 12345), new InetSocketAddress("127.0.0.1", 12345).toString()), Arguments.of(new InetSocketAddress("0.0.0.0", 0), new InetSocketAddress("0.0.0.0", 0).toString()), Arguments.of(new InetSocketAddress("::1", 8080), new InetSocketAddress("::1", 8080).toString()));
    }

    @Test
    void testToStringReturnsSocketAddressString() {
        // When
        String result = listener.toString();
        // Then
        // The implementation of ServerSocketListener delegates to
        // socketAddressToString(serverSocket.getLocalSocketAddress()).
        // For the purpose of this unit test we assume that the private helper
        // returns the same value as SocketAddress.toString().
        assertEquals(fakeAddress.toString(), result, "toString() should return the string representation of the local socket address");
    }

    @ParameterizedTest(name = "{index}: address={0} → expected={1}")
    @MethodSource("provideHappyPathAddresses")
    void testToStringWithVariousAddresses(SocketAddress address, String expected) {
        when(mockServerSocket.getLocalSocketAddress()).thenReturn(address);
        String result = listener.toString();
        assertEquals(expected, result, () -> "Expected toString() to return \"" + expected + "\" for address " + address);
    }

    @Test
    void testToStringWhenAddressIsNull() {
        when(mockServerSocket.getLocalSocketAddress()).thenReturn(null);
        String result = listener.toString();
        assertEquals("null", result, "toString() should return the literal string \"null\" when the address is null");
    }

    @Test
    void testToStringReflectsAddressChange() {
        SocketAddress first = new InetSocketAddress("127.0.0.1", 8080);
        SocketAddress second = new InetSocketAddress("192.168.1.100", 9090);
        when(mockServerSocket.getLocalSocketAddress()).thenReturn(first, second);
        String firstResult = listener.toString();
        String secondResult = listener.toString();
        assertEquals(first.toString(), firstResult, "First invocation should reflect the first address");
        assertEquals(second.toString(), secondResult, "Second invocation should reflect the updated address");
    }

    @Test
    void testToStringWhenServerSocketIsNull() {
        ServerSocketListener<Client> nullListener = new DummyListener(null);
        assertThrows(NullPointerException.class, nullListener::toString, "Calling toString() on a listener with a null ServerSocket should throw NPE");
    }

    @Test
    void testToStringPropagatesSecurityException() {
        when(mockServerSocket.getLocalSocketAddress()).thenThrow(new SecurityException("access denied"));
        SecurityException ex = assertThrows(SecurityException.class, listener::toString, "SecurityException should be propagated from getLocalSocketAddress()");
        assertEquals("access denied", ex.getMessage());
    }

    @Test
    void testToStringPropagatesRuntimeExceptionFromAddressToString() {
        SocketAddress badAddress = new SocketAddress() {

            @Override
            public String toString() {
                throw new IllegalStateException("bad address");
            }
        };
        when(mockServerSocket.getLocalSocketAddress()).thenReturn(badAddress);
        IllegalStateException ex = assertThrows(IllegalStateException.class, listener::toString, "IllegalStateException from address.toString() should be propagated");
        assertEquals("bad address", ex.getMessage());
    }
}