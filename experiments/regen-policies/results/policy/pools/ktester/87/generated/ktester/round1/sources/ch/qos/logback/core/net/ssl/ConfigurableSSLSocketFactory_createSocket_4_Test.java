package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ConfigurableSSLSocketFactory_createSocket_4_Test {

    @Mock
    SSLParametersConfiguration // mock configuration
    parameters;

    @Mock
    SSLSocketFactory // mock delegate factory
    delegate;

    @Mock
    SSLSocket // mock socket created by the delegate
    socket;

    // system‑under‑test
    ConfigurableSSLSocketFactory factory;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the factory with the mocked collaborators.
        factory = new ConfigurableSSLSocketFactory(parameters, delegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid interaction leakage between tests.
        clearInvocations(parameters, delegate, socket);
    }

    static Stream<Arguments> successfulCreationProvider() throws UnknownHostException {
        return Stream.of(// Normal operation – explicit local address/port
        Arguments.of("example.com", 443, InetAddress.getByName("127.0.0.1"), 0), // Null localHost – delegate should bind to default local address
        Arguments.of("example.com", 443, null, 0));
    }

    /**
     * Helper that extracts the underlying {@link SSLSocket} from an
     * {@link SSLConfigurableSocket}.  The implementation details of
     * {@code SSLConfigurableSocket} are not part of the public API, so we use
     * reflection to read the private field that holds the delegate socket.
     *
     * @param wrapper the wrapper supplied to {@link SSLParametersConfiguration#configure}
     * @return the delegate {@link SSLSocket}
     * @throws RuntimeException if the expected field cannot be accessed
     */
    private static SSLSocket extractUnderlyingSocket(SSLConfigurableSocket wrapper) {
        // The field name used by Logback's implementation is "socket".  Some
        // older versions used "delegate".  We try both, falling back to an
        // informative exception if neither is present.
        String[] possibleNames = { "socket", "delegate" };
        for (String name : possibleNames) {
            try {
                Field f = wrapper.getClass().getDeclaredField(name);
                f.setAccessible(true);
                Object value = f.get(wrapper);
                if (value instanceof SSLSocket) {
                    return (SSLSocket) value;
                }
            } catch (NoSuchFieldException ignored) {
                // try the next possible name
            } catch (IllegalAccessException e) {
                throw new RuntimeException("Unable to access field '" + name + "' on SSLConfigurableSocket", e);
            }
        }
        throw new RuntimeException("Could not locate underlying SSLSocket inside SSLConfigurableSocket");
    }

    @Test
    void createSocket_delegatesAndConfigures() throws IOException {
        // GIVEN
        String host = "example.com";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        // Stub the delegate to return the mocked socket.
        when(delegate.createSocket(host, port, localHost, localPort)).thenReturn(socket);
        // The configure method does not need to do anything for the test.
        doNothing().when(parameters).configure(any(SSLConfigurableSocket.class));
        // WHEN
        var result = factory.createSocket(host, port, localHost, localPort);
        // THEN
        assertSame(socket, result, "Returned socket should be the delegate's socket");
        verify(delegate, times(1)).createSocket(host, port, localHost, localPort);
        // Capture the argument passed to the configuration to ensure it wraps the correct socket.
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        verify(parameters, times(1)).configure(captor.capture());
        SSLConfigurableSocket configured = captor.getValue();
        assertNotNull(configured, "Configured socket wrapper must not be null");
        // Use reflection to obtain the underlying SSLSocket from the wrapper.
        SSLSocket underlying = extractUnderlyingSocket(configured);
        assertSame(socket, underlying, "SSLConfigurableSocket should wrap the socket returned by the delegate");
    }

    /**
     * Parameterized test for successful socket creation and configuration.
     * Covers:
     *  - normal operation with explicit local address/port
     *  - operation when localHost is {@code null}
     */
    @ParameterizedTest(name = "[{index}] host={0}, port={1}, localHost={2}, localPort={3}")
    @MethodSource("successfulCreationProvider")
    void createSocket_successful(String host, int port, InetAddress localHost, int localPort) throws Exception {
        // GIVEN
        when(delegate.createSocket(host, port, localHost, localPort)).thenReturn(socket);
        doNothing().when(parameters).configure(any(SSLConfigurableSocket.class));
        // WHEN
        Socket result = factory.createSocket(host, port, localHost, localPort);
        // THEN
        assertSame(socket, result, "Returned socket should be the delegate's socket");
        verify(delegate, times(1)).createSocket(host, port, localHost, localPort);
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        verify(parameters, times(1)).configure(captor.capture());
        SSLConfigurableSocket configured = captor.getValue();
        assertNotNull(configured, "Configured wrapper must not be null");
        // Verify the wrapper really contains the delegate socket.
        SSLSocket underlying = extractUnderlyingSocket(configured);
        assertSame(socket, underlying, "SSLConfigurableSocket should wrap the socket returned by the delegate");
    }

    @Test
    void createSocket_nullHost_throwsNullPointerException() throws Exception {
        // GIVEN
        String host = null;
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        when(delegate.createSocket(host, port, localHost, localPort)).thenThrow(new NullPointerException("host is null"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> factory.createSocket(host, port, localHost, localPort), "Null host should cause NullPointerException");
    }

    @Test
    void createSocket_negativeRemotePort_throwsIllegalArgumentException() throws Exception {
        // GIVEN
        String host = "example.com";
        int port = -1;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        when(delegate.createSocket(host, port, localHost, localPort)).thenThrow(new IllegalArgumentException("port < 0"));
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> factory.createSocket(host, port, localHost, localPort), "Negative remote port should propagate IllegalArgumentException");
    }

    @Test
    void createSocket_remotePortTooLarge_throwsIllegalArgumentException() throws Exception {
        // GIVEN
        String host = "example.com";
        // > 65535
        int port = 70000;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        when(delegate.createSocket(host, port, localHost, localPort)).thenThrow(new IllegalArgumentException("port > 65535"));
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> factory.createSocket(host, port, localHost, localPort), "Remote port > 65535 should propagate IllegalArgumentException");
    }

    @Test
    void createSocket_negativeLocalPort_throwsIllegalArgumentException() throws Exception {
        // GIVEN
        String host = "example.com";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = -5;
        when(delegate.createSocket(host, port, localHost, localPort)).thenThrow(new IllegalArgumentException("localPort < 0"));
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> factory.createSocket(host, port, localHost, localPort), "Negative local port should propagate IllegalArgumentException");
    }

    @Test
    void createSocket_remotePortZero_throwsIllegalArgumentException() throws Exception {
        // GIVEN
        String host = "example.com";
        // invalid remote port
        int port = 0;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        when(delegate.createSocket(host, port, localHost, localPort)).thenThrow(new IllegalArgumentException("remote port cannot be zero"));
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> factory.createSocket(host, port, localHost, localPort), "Remote port zero should propagate IllegalArgumentException");
    }

    @Test
    void createSocket_unknownHost_throwsUnknownHostException() throws Exception {
        // GIVEN
        String host = "nonexistent.invalid";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        when(delegate.createSocket(host, port, localHost, localPort)).thenThrow(new UnknownHostException("host not found"));
        // WHEN / THEN
        assertThrows(UnknownHostException.class, () -> factory.createSocket(host, port, localHost, localPort), "Unresolvable host should propagate UnknownHostException");
    }

    @Test
    void createSocket_ioFailure_throwsIOException() throws Exception {
        // GIVEN
        String host = "example.com";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        when(delegate.createSocket(host, port, localHost, localPort)).thenThrow(new IOException("simulated I/O error"));
        // WHEN / THEN
        assertThrows(IOException.class, () -> factory.createSocket(host, port, localHost, localPort), "Delegate I/O failure should propagate IOException");
    }

    @Test
    void createSocket_delegateReturnsPlainSocket_throwsClassCastException() throws Exception {
        // GIVEN
        String host = "example.com";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        // Return a plain Socket (not an SSLSocket) to trigger the cast failure.
        Socket plainSocket = mock(Socket.class);
        when(delegate.createSocket(host, port, localHost, localPort)).thenReturn(plainSocket);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> factory.createSocket(host, port, localHost, localPort), "Non‑SSLSocket return should cause ClassCastException");
    }

    @Test
    void createSocket_parametersConfigurationFails_throwsRuntimeException() throws Exception {
        // GIVEN
        String host = "example.com";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        when(delegate.createSocket(host, port, localHost, localPort)).thenReturn(socket);
        doThrow(new RuntimeException("configuration failure")).when(parameters).configure(any(SSLConfigurableSocket.class));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> factory.createSocket(host, port, localHost, localPort), "Exception from parameters.configure should propagate");
        assertEquals("configuration failure", ex.getMessage());
    }

    @Test
    void createSocket_nullDelegate_throwsNullPointerException() throws Exception {
        // GIVEN a factory constructed with a null delegate
        ConfigurableSSLSocketFactory nullDelegateFactory = new ConfigurableSSLSocketFactory(parameters, null);
        String host = "example.com";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> nullDelegateFactory.createSocket(host, port, localHost, localPort), "Calling createSocket with a null delegate should throw NullPointerException");
    }
}
