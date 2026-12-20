package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.net.ServerSocket;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.net.InetAddress;

@ExtendWith(MockitoExtension.class)
class ConfigurableSSLServerSocketFactory_createServerSocket_2_Test {

    // -----------------------------------------------------------------------
    @Mock
    SSLParametersConfiguration // dependency that configures the socket
    parameters;

    @Mock
    SSLServerSocketFactory // delegate that actually creates the socket
    delegate;

    @Mock
    SSLServerSocket // the socket returned by the delegate
    sslServerSocket;

    // class under test
    ConfigurableSSLServerSocketFactory factory;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the factory with the mocked dependencies for the majority of tests
        factory = new ConfigurableSSLServerSocketFactory(parameters, delegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference
        clearInvocations(parameters, delegate, sslServerSocket);
    }

    // -----------------------------------------------------------------------
    @Test
    void createServerSocket_configuresParametersAndReturnsDelegateSocket() throws IOException {
        // GIVEN
        int port = 12345;
        when(delegate.createServerSocket(port)).thenReturn(sslServerSocket);
        // WHEN
        ServerSocket result = factory.createServerSocket(port);
        // THEN
        // The socket returned by the factory must be the same instance the delegate produced
        assertSame(sslServerSocket, result, "Factory should return the delegate's socket");
        // The parameters configuration must be invoked exactly once
        verify(parameters, times(1)).configure(any(SSLConfigurableServerSocket.class));
        // The delegate must have been asked to create a socket for the supplied port
        verify(delegate, times(1)).createServerSocket(port);
    }

    @Test
    void createServerSocket_delegateThrowsIOException_propagatesException() throws IOException {
        // GIVEN
        // any value that triggers the exception in the mock
        int port = 0;
        when(delegate.createServerSocket(port)).thenThrow(new IOException("delegate failure"));
        // WHEN / THEN
        IOException ex = assertThrows(IOException.class, () -> factory.createServerSocket(port), "IOException from delegate should be propagated");
        assertEquals("delegate failure", ex.getMessage());
        verify(delegate).createServerSocket(port);
        verifyNoInteractions(parameters);
    }

    @Test
    void createServerSocket_delegateReturnsNonSSLServerSocket_throwsClassCastException() throws IOException {
        // GIVEN
        int port = 12345;
        // not an SSLServerSocket
        ServerSocket plainSocket = mock(ServerSocket.class);
        // unsafe cast to satisfy signature
        when(delegate.createServerSocket(port)).thenReturn((SSLServerSocket) plainSocket);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> factory.createServerSocket(port), "Casting a non‑SSLServerSocket should result in ClassCastException");
        verify(delegate).createServerSocket(port);
        verifyNoInteractions(parameters);
    }

    @Test
    void createServerSocket_parametersConfigureThrowsRuntimeException_propagatesException() throws IOException {
        // GIVEN
        int port = 8443;
        when(delegate.createServerSocket(port)).thenReturn(sslServerSocket);
        doThrow(new RuntimeException("configuration error")).when(parameters).configure(any(SSLConfigurableServerSocket.class));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> factory.createServerSocket(port), "RuntimeException from parameters.configure should be propagated");
        assertEquals("configuration error", ex.getMessage());
        verify(delegate).createServerSocket(port);
        verify(parameters).configure(any(SSLConfigurableServerSocket.class));
    }

    @Test
    void createServerSocket_nullDelegate_throwsNullPointerException() {
        // GIVEN
        factory = new ConfigurableSSLServerSocketFactory(parameters, null);
        int port = 8443;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> factory.createServerSocket(port), "Calling with a null delegate should throw NullPointerException");
    }

    @Test
    void createServerSocket_nullParameters_throwsNullPointerException() throws IOException {
        // GIVEN
        factory = new ConfigurableSSLServerSocketFactory(null, delegate);
        int port = 8443;
        when(delegate.createServerSocket(port)).thenReturn(sslServerSocket);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> factory.createServerSocket(port), "Calling with a null parameters configuration should throw NullPointerException");
        verify(delegate).createServerSocket(port);
    }

    @Test
    void createServerSocket_delegateReturnsNull_throwsNullPointerException() throws IOException {
        // GIVEN
        int port = 8443;
        when(delegate.createServerSocket(port)).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> factory.createServerSocket(port), "Null socket from delegate should cause NullPointerException when configuring");
        verify(delegate).createServerSocket(port);
        // parameters.configure is never reached because the cast yields null and the
        // subsequent SSLConfigurableServerSocket constructor (or configure) dereferences it.
    }

    @Test
    void createServerSocket_delegateThrowsSecurityException_propagatesException() throws IOException {
        // GIVEN
        int port = 80;
        when(delegate.createServerSocket(port)).thenThrow(new SecurityException("no permission"));
        // WHEN / THEN
        SecurityException ex = assertThrows(SecurityException.class, () -> factory.createServerSocket(port), "SecurityException from delegate should be propagated");
        assertEquals("no permission", ex.getMessage());
        verify(delegate).createServerSocket(port);
        verifyNoInteractions(parameters);
    }

    @Test
    void createServerSocket_delegateThrowsIllegalArgumentException_propagatesException() throws IOException {
        // GIVEN
        int port = -1;
        when(delegate.createServerSocket(port)).thenThrow(new IllegalArgumentException("invalid port"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> factory.createServerSocket(port), "IllegalArgumentException from delegate should be propagated");
        assertEquals("invalid port", ex.getMessage());
        verify(delegate).createServerSocket(port);
        verifyNoInteractions(parameters);
    }
}
