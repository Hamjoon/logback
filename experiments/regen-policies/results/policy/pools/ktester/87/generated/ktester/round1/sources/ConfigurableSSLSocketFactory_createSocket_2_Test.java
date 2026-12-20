package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.net.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConfigurableSSLSocketFactory_createSocket_2_Test {

    // ---------------------------------------------------------------------
    @Mock
    SSLParametersConfiguration // dependency that configures the socket
    mockParameters;

    @Mock
    SSLSocketFactory // delegate that actually creates the socket
    mockDelegate;

    @InjectMocks
    ConfigurableSSLSocketFactory // class under test
    socketFactory;

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference
        clearInvocations(mockParameters, mockDelegate);
    }

    private static Stream<Arguments> provideInvalidArguments() {
        return Stream.of(// null host – delegate typically throws NullPointerException or IllegalArgumentException
        Arguments.of(null, 443, NullPointerException.class), // negative port – IllegalArgumentException
        Arguments.of(getInetAddress("::1"), -1, IllegalArgumentException.class), // port > 65535 – IllegalArgumentException
        Arguments.of(getInetAddress("::1"), 70000, IllegalArgumentException.class));
    }

    private static InetAddress getInetAddress(String host) {
        try {
            return InetAddress.getByName(host);
        } catch (UnknownHostException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void createSocket_delegatesCreationAndAppliesConfiguration() throws IOException {
        // GIVEN
        InetAddress host = InetAddress.getByName("127.0.0.1");
        int port = 443;
        SSLSocket mockedSocket = mock(SSLSocket.class);
        when(mockDelegate.createSocket(host, port)).thenReturn(mockedSocket);
        // WHEN
        java.net.Socket result = socketFactory.createSocket(host, port);
        // THEN
        // 1. The delegate must have been asked to create the socket.
        verify(mockDelegate, times(1)).createSocket(host, port);
        // 2. The SSLParametersConfiguration must have been invoked to configure the socket.
        verify(mockParameters, times(1)).configure(any(SSLConfigurableSocket.class));
        // 3. The socket returned by the factory is the same instance produced by the delegate.
        assertSame(mockedSocket, result, "Factory should return the socket created by the delegate");
    }

    @Test
    void createSocket_propagatesIOExceptionFromDelegate() throws IOException {
        // GIVEN
        InetAddress host = InetAddress.getByName("10.0.0.1");
        int port = 8443;
        IOException ioException = new IOException("delegate failure");
        when(mockDelegate.createSocket(host, port)).thenThrow(ioException);
        // WHEN / THEN
        IOException thrown = assertThrows(IOException.class, () -> socketFactory.createSocket(host, port), "IOException from delegate should be propagated");
        assertSame(ioException, thrown);
        // Verify that configuration is NOT attempted when creation fails.
        verify(mockParameters, never()).configure(any());
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => host={0}, port={1}, expected={2}")
    @MethodSource("provideInvalidArguments")
    void createSocket_invalidArgumentsPropagateDelegateException(InetAddress host, int port, Class<? extends Throwable> expectedException) throws Exception {
        // GIVEN
        when(mockDelegate.createSocket(host, port)).thenThrow(expectedException.getDeclaredConstructor(String.class).newInstance("delegate validation failure"));
        // WHEN / THEN
        Throwable thrown = assertThrows(expectedException, () -> socketFactory.createSocket(host, port), "Expected exception to be propagated from delegate");
        verify(mockParameters, never()).configure(any());
    }

    // -----------------------------------------------------------------
    @Test
    void createSocket_configurationThrowsRuntimeException() throws IOException {
        // GIVEN
        InetAddress host = InetAddress.getByName("10.0.0.1");
        int port = 443;
        SSLSocket mockedSocket = mock(SSLSocket.class);
        when(mockDelegate.createSocket(host, port)).thenReturn(mockedSocket);
        RuntimeException configException = new RuntimeException("configuration failure");
        doThrow(configException).when(mockParameters).configure(any(SSLConfigurableSocket.class));
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> socketFactory.createSocket(host, port), "RuntimeException from configuration should be propagated");
        assertSame(configException, thrown);
        verify(mockDelegate, times(1)).createSocket(host, port);
    }

    // -----------------------------------------------------------------
    @Test
    void createSocket_delegateReturnsNonSSLSocket_throwsClassCastException() throws IOException {
        // GIVEN
        InetAddress host = InetAddress.getByName("127.0.0.1");
        int port = 443;
        // not an SSLSocket
        Socket plainSocket = mock(Socket.class);
        when(mockDelegate.createSocket(host, port)).thenReturn(plainSocket);
        // WHEN / THEN
        ClassCastException thrown = assertThrows(ClassCastException.class, () -> socketFactory.createSocket(host, port), "A non‑SSLSocket returned by the delegate must cause ClassCastException");
        verify(mockParameters, never()).configure(any());
    }

    // -----------------------------------------------------------------
    @Test
    void createSocket_delegateThrowsSecurityException_propagates() throws IOException {
        // GIVEN
        InetAddress host = InetAddress.getByName("192.168.1.100");
        int port = 443;
        SecurityException secEx = new SecurityException("security manager denied");
        when(mockDelegate.createSocket(host, port)).thenThrow(secEx);
        // WHEN / THEN
        SecurityException thrown = assertThrows(SecurityException.class, () -> socketFactory.createSocket(host, port), "SecurityException from delegate should be propagated");
        assertSame(secEx, thrown);
        verify(mockParameters, never()).configure(any());
    }

    // -----------------------------------------------------------------
    @Test
    void createSocket_delegateThrowsConnectException_propagates() throws IOException {
        // GIVEN
        InetAddress host = InetAddress.getByName("10.0.0.2");
        int port = 443;
        ConnectException connEx = new ConnectException("connection refused");
        when(mockDelegate.createSocket(host, port)).thenThrow(connEx);
        // WHEN / THEN
        ConnectException thrown = assertThrows(ConnectException.class, () -> socketFactory.createSocket(host, port), "ConnectException from delegate should be propagated");
        assertSame(connEx, thrown);
        verify(mockParameters, never()).configure(any());
    }

    // -----------------------------------------------------------------
    @Test
    void createSocket_delegateThrowsSocketTimeoutException_propagates() throws IOException {
        // GIVEN
        InetAddress host = InetAddress.getByName("10.0.0.3");
        int port = 443;
        SocketTimeoutException timeoutEx = new SocketTimeoutException("connect timed out");
        when(mockDelegate.createSocket(host, port)).thenThrow(timeoutEx);
        // WHEN / THEN
        SocketTimeoutException thrown = assertThrows(SocketTimeoutException.class, () -> socketFactory.createSocket(host, port), "SocketTimeoutException from delegate should be propagated");
        assertSame(timeoutEx, thrown);
        verify(mockParameters, never()).configure(any());
    }
}