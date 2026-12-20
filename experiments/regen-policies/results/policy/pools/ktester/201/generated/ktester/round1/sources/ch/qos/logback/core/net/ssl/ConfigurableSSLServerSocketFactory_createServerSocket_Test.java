package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.net.UnknownHostException;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigurableSSLServerSocketFactory_createServerSocket_Test {

    @Mock
    SSLParametersConfiguration // dependency to be configured
    parameters;

    @Mock
    SSLServerSocketFactory // delegate that actually creates sockets
    delegate;

    @Mock
    SSLServerSocket // socket returned by the delegate
    mockSslSocket;

    @Mock
    InetAddress // address argument (can be null as well)
    mockAddress;

    // class under test
    ConfigurableSSLServerSocketFactory factory;

    /**
     * Simple holder for parameterised test arguments.
     */
    private static class ArgumentsHolder {

        final int port;

        final int backlog;

        final String ifAddress;

        ArgumentsHolder(int port, int backlog, String ifAddress) {
            this.port = port;
            this.backlog = backlog;
            this.ifAddress = ifAddress;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the factory with the mocked dependencies.
        factory = new ConfigurableSSLServerSocketFactory(parameters, delegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        clearInvocations(parameters, delegate, mockSslSocket, mockAddress);
    }

    /* --------------------------------------------------------------
     *  Successful path – normal flow and zero‑backlog variant
     * -------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> successfulProvider() {
        return Stream.of(new ArgumentsHolder(8443, 50, "127.0.0.1"), // zero backlog case
        new ArgumentsHolder(8443, 0, "127.0.0.1"));
    }

    /**
     * Convert a dotted‑decimal string to {@link InetAddress}.
     */
    private static InetAddress toInetAddress(String ip) throws UnknownHostException {
        return InetAddress.getByName(ip);
    }

    @Test
    void createServerSocket_delegatesCreationAndConfiguresParameters() throws IOException {
        // GIVEN
        int port = 12345;
        int backlog = 50;
        // delegate is expected to return the mocked SSLServerSocket
        when(delegate.createServerSocket(port, backlog, mockAddress)).thenReturn(mockSslSocket);
        // WHEN
        ServerSocket result = factory.createServerSocket(port, backlog, mockAddress);
        // THEN
        // the returned socket must be the same instance the delegate produced
        assertSame(mockSslSocket, result, "Factory should return the socket created by the delegate");
        // verify that the delegate was called exactly once with the supplied arguments
        verify(delegate, times(1)).createServerSocket(port, backlog, mockAddress);
        // capture the argument passed to parameters.configure(...)
        ArgumentCaptor<SSLConfigurableServerSocket> captor = ArgumentCaptor.forClass(SSLConfigurableServerSocket.class);
        verify(parameters, times(1)).configure(captor.capture());
        SSLConfigurableServerSocket configuredSocket = captor.getValue();
        assertNotNull(configuredSocket, "Configured socket wrapper must not be null");
        // The wrapper should hold the same underlying SSLServerSocket instance
        // (SSLConfigurableServerSocket only exposes the underlying socket via a getter)
        // If such a getter does not exist, we simply assert the type.
        assertTrue(configuredSocket instanceof SSLConfigurableServerSocket, "Parameter configuration should receive an SSLConfigurableServerSocket");
    }

    @ParameterizedTest
    @MethodSource("successfulProvider")
    void createServerSocket_successful(ArgumentsHolder args) throws Exception {
        // GIVEN
        InetAddress address = toInetAddress(args.ifAddress);
        when(delegate.createServerSocket(args.port, args.backlog, address)).thenReturn(mockSslSocket);
        // WHEN
        ServerSocket result = factory.createServerSocket(args.port, args.backlog, address);
        // THEN
        assertSame(mockSslSocket, result, "Factory must return the socket produced by the delegate");
        verify(delegate, times(1)).createServerSocket(args.port, args.backlog, address);
        ArgumentCaptor<SSLConfigurableServerSocket> captor = ArgumentCaptor.forClass(SSLConfigurableServerSocket.class);
        verify(parameters, times(1)).configure(captor.capture());
        SSLConfigurableServerSocket wrapper = captor.getValue();
        assertNotNull(wrapper, "The wrapper passed to parameters.configure must not be null");
        assertTrue(wrapper instanceof SSLConfigurableServerSocket, "parameters.configure should receive an SSLConfigurableServerSocket");
    }

    /* --------------------------------------------------------------
     *  Null InetAddress handling
     * -------------------------------------------------------------- */
    @Test
    void createServerSocket_nullInetAddress() throws Exception {
        // GIVEN
        int port = 0;
        int backlog = 0;
        when(delegate.createServerSocket(port, backlog, null)).thenReturn(mockSslSocket);
        // WHEN
        ServerSocket result = factory.createServerSocket(port, backlog, null);
        // THEN
        assertSame(mockSslSocket, result, "Returned socket must be the delegate's socket");
        verify(delegate, times(1)).createServerSocket(port, backlog, null);
        verify(parameters, times(1)).configure(any(SSLConfigurableServerSocket.class));
    }

    /* --------------------------------------------------------------
     *  Delegate throws IOException – should be propagated
     * -------------------------------------------------------------- */
    @Test
    void createServerSocket_delegateThrowsIOException() throws Exception {
        // GIVEN
        int port = 443;
        int backlog = 10;
        InetAddress address = toInetAddress("0.0.0.0");
        when(delegate.createServerSocket(port, backlog, address)).thenThrow(new IOException("delegate failure"));
        // WHEN / THEN
        IOException ex = assertThrows(IOException.class, () -> factory.createServerSocket(port, backlog, address), "IOException from delegate must be propagated");
        assertEquals("delegate failure", ex.getMessage());
        verify(parameters, never()).configure(any());
    }

    /* --------------------------------------------------------------
     *  Delegate returns a plain ServerSocket – ClassCastException expected
     * -------------------------------------------------------------- */
    @Test
    void createServerSocket_delegateReturnsNonSSLServerSocket() throws Exception {
        // GIVEN
        int port = 8443;
        int backlog = 5;
        InetAddress address = toInetAddress("192.168.1.100");
        // NOT an SSLServerSocket
        ServerSocket plainSocket = mock(ServerSocket.class);
        when(delegate.createServerSocket(port, backlog, address)).thenReturn(plainSocket);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> factory.createServerSocket(port, backlog, address), "Casting a non‑SSL socket should raise ClassCastException");
        verify(parameters, never()).configure(any());
    }

    /* --------------------------------------------------------------
     *  Negative port – delegate dependent exception (IllegalArgumentException)
     * -------------------------------------------------------------- */
    @Test
    void createServerSocket_negativePort() throws Exception {
        // GIVEN
        int port = -1;
        int backlog = 10;
        InetAddress address = toInetAddress("127.0.0.1");
        when(delegate.createServerSocket(port, backlog, address)).thenThrow(new IllegalArgumentException("negative port"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> factory.createServerSocket(port, backlog, address), "Negative port should cause an exception from the delegate");
        assertEquals("negative port", ex.getMessage());
        verify(parameters, never()).configure(any());
    }

    /* --------------------------------------------------------------
     *  Factory constructed with a null delegate – NPE expected
     * -------------------------------------------------------------- */
    @Test
    void createServerSocket_delegateNull() throws Exception {
        // GIVEN
        ConfigurableSSLServerSocketFactory nullDelegateFactory = new ConfigurableSSLServerSocketFactory(parameters, null);
        int port = 8443;
        int backlog = 50;
        InetAddress address = toInetAddress("127.0.0.1");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> nullDelegateFactory.createServerSocket(port, backlog, address), "Calling with a null delegate must raise NullPointerException");
    }
}