package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import javax.net.SocketFactory;
import java.net.InetAddress;
import java.net.Socket;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DefaultSocketConnector_setSocketFactory_Test {

    // arbitrary, never actually used because of mocking
    private static final int DUMMY_PORT = 12345;

    @Mock
    SocketFactory mockSocketFactory;

    @Mock
    Socket mockSocket;

    private DefaultSocketConnector connector;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Use loopback address – the actual network connection will never be made
        InetAddress address = InetAddress.getLoopbackAddress();
        // Use a simple FixedDelay with zero initial and retry delays – they are irrelevant here
        connector = new DefaultSocketConnector(address, DUMMY_PORT, 0L, 0L);
        // Stub the factory to return the mocked socket for any host/port combination.
        // The stub is marked lenient because some tests (parameterized) never trigger it.
        lenient().when(mockSocketFactory.createSocket(any(InetAddress.class), anyInt())).thenReturn(mockSocket);
    }

    /**
     * Supplies a stream of valid SocketFactory instances for the parameterized test.
     * Includes:
     * <ul>
     *   <li>A Mockito mock (already prepared in {@link #setupBeforeEach()})</li>
     *   <li>A minimal custom implementation that never creates a real socket</li>
     * </ul>
     *
     * @return stream of SocketFactory objects
     */
    private static Stream<SocketFactory> validSocketFactoryProvider() throws Exception {
        // 1) A Mockito mock – independent of the test instance
        SocketFactory mockFactory = mock(SocketFactory.class);
        when(mockFactory.createSocket(any(InetAddress.class), anyInt())).thenReturn(mock(Socket.class));
        // 2) A simple custom factory implementation
        SocketFactory customFactory = new SocketFactory() {

            @Override
            public Socket createSocket(String host, int port) {
                throw new UnsupportedOperationException("Not needed for this test");
            }

            @Override
            public Socket createSocket(InetAddress host, int port) {
                throw new UnsupportedOperationException("Not needed for this test");
            }

            @Override
            public Socket createSocket(String host, int port, InetAddress localHost, int localPort) {
                throw new UnsupportedOperationException("Not needed for this test");
            }

            @Override
            public Socket createSocket(InetAddress address, int port, InetAddress localAddress, int localPort) {
                throw new UnsupportedOperationException("Not needed for this test");
            }
        };
        return Stream.of(mockFactory, customFactory);
    }

    /**
     * Verifies that {@link DefaultSocketConnector#setSocketFactory(SocketFactory)} correctly
     * stores the supplied factory and that the {@link DefaultSocketConnector#call()} method
     * uses it to create the socket.
     */
    @Test
    void testSetSocketFactory() throws Exception {
        // GIVEN – a connector with a mocked SocketFactory
        connector.setSocketFactory(mockSocketFactory);
        // WHEN – we invoke the connector to obtain a socket
        Socket result = connector.call();
        // THEN – the socket returned should be the one produced by the mocked factory
        assertSame(mockSocket, result, "Connector should return the socket created by the injected factory");
        // Retrieve the private address and port fields via reflection for verification
        Field addressField = DefaultSocketConnector.class.getDeclaredField("address");
        addressField.setAccessible(true);
        InetAddress address = (InetAddress) addressField.get(connector);
        Field portField = DefaultSocketConnector.class.getDeclaredField("port");
        portField.setAccessible(true);
        int port = (int) portField.get(connector);
        // AND – the factory should have been called exactly once with the expected address and port
        verify(mockSocketFactory, times(1)).createSocket(eq(address), eq(port));
    }

    /**
     * Verifies that {@link DefaultSocketConnector#setSocketFactory(SocketFactory)} correctly
     * stores the supplied factory and that the {@link DefaultSocketConnector#call()} method
     * uses it to create the socket.
     */
    @Test
    void testSetSocketFactory_usesFactoryInCall() throws Exception {
        // GIVEN – a connector with a mocked SocketFactory
        connector.setSocketFactory(mockSocketFactory);
        // WHEN – we invoke the connector to obtain a socket
        Socket result = connector.call();
        // THEN – the socket returned should be the one produced by the mocked factory
        assertSame(mockSocket, result, "Connector should return the socket created by the injected factory");
        // Retrieve the private address and port fields via reflection for verification
        Field addressField = DefaultSocketConnector.class.getDeclaredField("address");
        addressField.setAccessible(true);
        InetAddress address = (InetAddress) addressField.get(connector);
        Field portField = DefaultSocketConnector.class.getDeclaredField("port");
        portField.setAccessible(true);
        int port = (int) portField.get(connector);
        // AND – the factory should have been called exactly once with the expected address and port
        verify(mockSocketFactory, times(1)).createSocket(eq(address), eq(port));
    }

    /**
     * Parameterized test that validates the internal {@code socketFactory} field
     * after calling {@link DefaultSocketConnector#setSocketFactory(SocketFactory)}.
     * The test covers the JSON‑specified case “setSocketFactory - valid SocketFactory”.
     *
     * @param factory the SocketFactory instance to inject
     */
    @ParameterizedTest(name = "[{index}] setSocketFactory with {0}")
    @MethodSource("validSocketFactoryProvider")
    void testSetSocketFactory_storesReference(SocketFactory factory) throws Exception {
        // GIVEN – a connector (factory may be a mock or a simple custom implementation)
        connector.setSocketFactory(factory);
        // WHEN – we read the private field via reflection
        Field f = DefaultSocketConnector.class.getDeclaredField("socketFactory");
        f.setAccessible(true);
        Object stored = f.get(connector);
        // THEN – the stored reference must be exactly the one we supplied
        assertSame(factory, stored, "The socketFactory field should contain the exact instance passed to setSocketFactory");
    }
}
