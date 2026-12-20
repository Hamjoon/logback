package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import javax.net.SocketFactory;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.net.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigurableSSLSocketFactory_createSocket_3_Test {

    // -----------------------------------------------------------------------
    @Mock
    SSLParametersConfiguration // dependency that configures the socket
    mockParameters;

    @Mock
    SSLSocketFactory // the delegate that actually creates the socket
    mockDelegate;

    @Mock
    SSLSocket // socket returned by the delegate
    mockSslSocket;

    // class under test
    ConfigurableSSLSocketFactory factory;

    @BeforeEach
    void setupBeforeEach() {
        // Build the factory with the mocked collaborators.
        factory = new ConfigurableSSLSocketFactory(mockParameters, mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to keep each test isolated.
        clearInvocations(mockParameters, mockDelegate, mockSslSocket);
    }

    private static Stream<Arguments> normalOperationProvider() {
        return Stream.of(Arguments.of("example.com", 443), Arguments.of("localhost", 0), Arguments.of("127.0.0.1", 65535));
    }

    // -----------------------------------------------------------------------
    @Test
    void createSocket_configuresParametersAndReturnsDelegateSocket() throws IOException {
        // GIVEN
        String host = "example.com";
        int port = 443;
        // The delegate should return the mocked SSLSocket when asked to create one.
        when(mockDelegate.createSocket(host, port)).thenReturn(mockSslSocket);
        // WHEN
        var result = factory.createSocket(host, port);
        // THEN
        // 1. The returned socket must be the one produced by the delegate.
        assertSame(mockSslSocket, result, "Factory should return the delegate's socket");
        // 2. The delegate must have been called exactly once with the supplied host/port.
        verify(mockDelegate, times(1)).createSocket(host, port);
        // 3. The parameters configuration must have been invoked once with an
        //    SSLConfigurableSocket that wraps the same SSLSocket.
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        verify(mockParameters, times(1)).configure(captor.capture());
        SSLConfigurableSocket captured = captor.getValue();
        // The captured wrapper should hold the same underlying SSLSocket.
        // SSLConfigurableSocket does not expose the wrapped socket publicly, but we can
        // at least assert that the wrapper is not null and is of the expected type.
        assertNotNull(captured, "Configured wrapper must not be null");
    }

    // -----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] host={0}, port={1}")
    @MethodSource("normalOperationProvider")
    void createSocket_normalOperation(String host, int port) throws IOException {
        // GIVEN
        when(mockDelegate.createSocket(host, port)).thenReturn(mockSslSocket);
        // WHEN
        Socket result = factory.createSocket(host, port);
        // THEN
        assertSame(mockSslSocket, result, "Factory should return the delegate's socket");
        verify(mockDelegate, times(1)).createSocket(host, port);
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        verify(mockParameters, times(1)).configure(captor.capture());
        SSLConfigurableSocket captured = captor.getValue();
        assertNotNull(captured, "Configured wrapper must not be null");
    }

    // -----------------------------------------------------------------------
    @Test
    void createSocket_unknownHostExceptionPropagated() throws IOException {
        String host = "nonexistent.host";
        int port = 443;
        when(mockDelegate.createSocket(host, port)).thenThrow(new UnknownHostException("host not found"));
        assertThrows(UnknownHostException.class, () -> factory.createSocket(host, port), "UnknownHostException must be propagated");
    }

    @Test
    void createSocket_ioExceptionPropagated() throws IOException {
        String host = "example.com";
        int port = 443;
        when(mockDelegate.createSocket(host, port)).thenThrow(new IOException("network error"));
        assertThrows(IOException.class, () -> factory.createSocket(host, port), "IOException must be propagated");
    }

    @Test
    void createSocket_nullHostPropagatesNullPointerException()throws Exception {
        String host = null;
        int port = 443;
        // The mock delegate will throw NPE when called with a null host.
        when(mockDelegate.createSocket(host, port)).thenThrow(new NullPointerException("host is null"));
        assertThrows(NullPointerException.class, () -> factory.createSocket(host, port), "NullPointerException from delegate must be propagated");
    }

    @Test
    void createSocket_negativePortPropagatesException()throws Exception {
        String host = "example.com";
        int port = -1;
        when(mockDelegate.createSocket(host, port)).thenThrow(new IllegalArgumentException("illegal port"));
        assertThrows(IllegalArgumentException.class, () -> factory.createSocket(host, port), "IllegalArgumentException for negative port must be propagated");
    }

    @Test
    void createSocket_portTooLargePropagatesException()throws Exception {
        String host = "example.com";
        int port = 70000;
        when(mockDelegate.createSocket(host, port)).thenThrow(new IllegalArgumentException("port out of range"));
        assertThrows(IllegalArgumentException.class, () -> factory.createSocket(host, port), "Exception for out‑of‑range port must be propagated");
    }

    // -----------------------------------------------------------------------
    @Test
    void createSocket_delegateReturnsPlainSocket_throwsClassCastException() throws IOException {
        String host = "example.com";
        int port = 443;
        Socket plainSocket = mock(Socket.class);
        when(mockDelegate.createSocket(host, port)).thenReturn(plainSocket);
        assertThrows(ClassCastException.class, () -> factory.createSocket(host, port), "Casting a non‑SSLSocket to SSLSocket should cause ClassCastException");
    }

    // -----------------------------------------------------------------------
    @Test
    void createSocket_securityExceptionPropagated() throws IOException {
        String host = "secure.example.com";
        int port = 443;
        when(mockDelegate.createSocket(host, port)).thenThrow(new SecurityException("blocked by security manager"));
        assertThrows(SecurityException.class, () -> factory.createSocket(host, port), "SecurityException must be propagated");
    }

    // -----------------------------------------------------------------------
    @Test
    void createSocket_nullParametersConfiguration_throwsNullPointerException() throws IOException {
        // Build a factory with a null configuration reference.
        ConfigurableSSLSocketFactory nullConfigFactory = new ConfigurableSSLSocketFactory(null, mockDelegate);
        String host = "example.com";
        int port = 443;
        when(mockDelegate.createSocket(host, port)).thenReturn(mockSslSocket);
        assertThrows(NullPointerException.class, () -> nullConfigFactory.createSocket(host, port), "Calling configure on a null SSLParametersConfiguration should NPE");
    }

    // -----------------------------------------------------------------------
    @Test
    void createSocket_delegateReturnsNullSocket_throwsNullPointerException() throws IOException {
        String host = "example.com";
        int port = 443;
        when(mockDelegate.createSocket(host, port)).thenReturn(null);
        // Simulate that the parameters.configure call will NPE because it receives a wrapper around null.
        doThrow(new NullPointerException("socket is null")).when(mockParameters).configure(any());
        assertThrows(NullPointerException.class, () -> factory.createSocket(host, port), "Null socket from delegate should lead to NPE in configure()");
    }

    // -----------------------------------------------------------------------
    @Test
    void createSocket_parametersConfigureThrowsRuntimeException() throws IOException {
        String host = "example.com";
        int port = 443;
        when(mockDelegate.createSocket(host, port)).thenReturn(mockSslSocket);
        doThrow(new IllegalArgumentException("bad parameters")).when(mockParameters).configure(any());
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> factory.createSocket(host, port), "Runtime exception from configure() must be propagated");
        assertEquals("bad parameters", ex.getMessage());
    }

    // -----------------------------------------------------------------------
    @Test
    void createSocket_emptyHostStringPropagatesException() throws IOException {
        String host = "";
        int port = 443;
        when(mockDelegate.createSocket(host, port)).thenThrow(new IllegalArgumentException("empty host"));
        assertThrows(IllegalArgumentException.class, () -> factory.createSocket(host, port), "Exception for empty host should be propagated");
    }
}