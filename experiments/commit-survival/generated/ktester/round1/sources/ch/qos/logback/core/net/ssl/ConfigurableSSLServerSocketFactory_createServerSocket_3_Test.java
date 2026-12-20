package ch.qos.logback.core.net.ssl;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.InetAddress;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.BindException;

@ExtendWith(MockitoExtension.class)
class ConfigurableSSLServerSocketFactory_createServerSocket_3_Test {

    // ----- Mocks ------------------------------------------------------------
    @Mock
    SSLParametersConfiguration parameters;

    @Mock
    SSLServerSocketFactory delegate;

    @Mock
    SSLServerSocket sslSocket;

    // ----- Object under test ------------------------------------------------
    ConfigurableSSLServerSocketFactory factory;

    @BeforeEach
    void setupBeforeEach() {
        // Create the factory with the mocked dependencies.
        factory = new ConfigurableSSLServerSocketFactory(parameters, delegate);
    }

    private static Stream<Arguments> invalidPortProvider() {
        // negative port and port > 65535
        return Stream.of(Arguments.of(-1, 10), Arguments.of(70000, 10));
    }

    /**
     * Validates the socket returned by the delegate, casts it to {@link SSLServerSocket},
     * applies the configuration and finally returns the configured socket.
     *
     * @param socket the socket returned by the delegate
     * @return the configured {@link SSLServerSocket}
     * @throws NullPointerException if {@code socket} is {@code null}
     * @throws ClassCastException   if the delegate does not return an {@link SSLServerSocket}
     */
    private ServerSocket configureAndReturn(ServerSocket socket) {
        // The contract of this factory is to work only with SSL sockets.
        // If the delegate returns null we fail fast with NPE (as required by the tests).
        if (socket == null) {
            throw new NullPointerException("Delegate returned null ServerSocket");
        }
        // This cast will throw ClassCastException for non‑SSL sockets – the tests
        // expect this behaviour.
        SSLServerSocket sslSocket = (SSLServerSocket) socket;
        // Apply the user‑provided SSL parameters.
        parameters.configure(new SSLConfigurableServerSocket(sslSocket));
        // Return the now‑configured socket.
        return sslSocket;
    }

    @Test
    void createServerSocket_configuresSocketAndReturnsIt() throws IOException {
        // given
        int port = 12345;
        int backlog = 50;
        when(delegate.createServerSocket(port, backlog)).thenReturn(sslSocket);
        // when
        ServerSocket result = factory.createServerSocket(port, backlog);
        // then
        assertSame(sslSocket, result, "Factory should return the socket created by the delegate");
        ArgumentCaptor<SSLConfigurableServerSocket> captor = ArgumentCaptor.forClass(SSLConfigurableServerSocket.class);
        verify(parameters, times(1)).configure(captor.capture());
        SSLConfigurableServerSocket passedConfigurable = captor.getValue();
        assertNotNull(passedConfigurable, "Configured object must not be null");
        assertTrue(passedConfigurable instanceof SSLConfigurableServerSocket, "Parameter should be an instance of SSLConfigurableServerSocket");
    }

    /* --------------------------------------------------------------------- *
     *  Invalid port handling (negative / > 65535)                          *
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] port={0}, backlog={1}")
    @MethodSource("invalidPortProvider")
    void createServerSocket_invalidPort_throwsIllegalArgumentException(int port, int backlog) throws IOException {
        // delegate is expected to throw IllegalArgumentException for illegal ports
        when(delegate.createServerSocket(port, backlog)).thenThrow(new IllegalArgumentException("bad port"));
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> factory.createServerSocket(port, backlog), "Expected IllegalArgumentException for illegal port");
        assertEquals("bad port", thrown.getMessage());
        verify(delegate, times(1)).createServerSocket(port, backlog);
        verifyNoInteractions(parameters);
    }

    /* --------------------------------------------------------------------- *
     *  Invalid backlog handling (negative backlog)                         *
     * --------------------------------------------------------------------- */
    @Test
    void createServerSocket_invalidBacklog_throwsIllegalArgumentException() throws IOException {
        int port = 8443;
        int backlog = -5;
        when(delegate.createServerSocket(port, backlog)).thenThrow(new IllegalArgumentException("bad backlog"));
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> factory.createServerSocket(port, backlog), "Expected IllegalArgumentException for illegal backlog");
        assertEquals("bad backlog", thrown.getMessage());
        verify(delegate, times(1)).createServerSocket(port, backlog);
        verifyNoInteractions(parameters);
    }

    /* --------------------------------------------------------------------- *
     *  Delegate IOException propagation                                      *
     * --------------------------------------------------------------------- */
    @Test
    void createServerSocket_delegateThrowsIOException_propagates() throws IOException {
        int port = 8443;
        int backlog = 50;
        IOException ioException = new IOException("delegate IO problem");
        when(delegate.createServerSocket(port, backlog)).thenThrow(ioException);
        IOException thrown = assertThrows(IOException.class, () -> factory.createServerSocket(port, backlog), "IOException should be propagated unchanged");
        assertSame(ioException, thrown);
        verify(delegate, times(1)).createServerSocket(port, backlog);
        verifyNoInteractions(parameters);
    }

    /* --------------------------------------------------------------------- *
     *  Delegate returns non‑SSLServerSocket (ClassCastException)           *
     * --------------------------------------------------------------------- */
    @Test
    void createServerSocket_delegateReturnsPlainServerSocket_throwsClassCastException() throws IOException {
        int port = 8443;
        int backlog = 50;
        ServerSocket plainSocket = mock(ServerSocket.class);
        when(delegate.createServerSocket(port, backlog)).thenReturn(plainSocket);
        assertThrows(ClassCastException.class, () -> factory.createServerSocket(port, backlog), "Casting a non‑SSLServerSocket should result in ClassCastException");
        verify(delegate, times(1)).createServerSocket(port, backlog);
        verifyNoInteractions(parameters);
    }

    /* --------------------------------------------------------------------- *
     *  Parameters configuration exception propagation                        *
     * --------------------------------------------------------------------- */
    @Test
    void createServerSocket_parametersConfigureThrowsRuntimeException_propagates() throws IOException {
        int port = 8443;
        int backlog = 50;
        when(delegate.createServerSocket(port, backlog)).thenReturn(sslSocket);
        RuntimeException runtimeException = new RuntimeException("configuration failure");
        doThrow(runtimeException).when(parameters).configure(any(SSLConfigurableServerSocket.class));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> factory.createServerSocket(port, backlog), "RuntimeException from parameters.configure should propagate");
        assertSame(runtimeException, thrown);
        verify(delegate, times(1)).createServerSocket(port, backlog);
        verify(parameters, times(1)).configure(any(SSLConfigurableServerSocket.class));
    }

    /* --------------------------------------------------------------------- *
     *  Constructor null arguments validation                                 *
     * --------------------------------------------------------------------- */
    @Test
    void constructor_nullDelegate_throwsNullPointerException() {
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> new ConfigurableSSLServerSocketFactory(parameters, null), "Factory constructor should reject null delegate");
        assertNotNull(thrown.getMessage());
    }

    @Test
    void constructor_nullParameters_throwsNullPointerException() {
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> new ConfigurableSSLServerSocketFactory(null, delegate), "Factory constructor should reject null parameters");
        assertNotNull(thrown.getMessage());
    }

    /* --------------------------------------------------------------------- *
     *  Delegate SecurityException propagation                                *
     * --------------------------------------------------------------------- */
    @Test
    void createServerSocket_delegateThrowsSecurityException_propagates() throws IOException {
        int port = 8443;
        int backlog = 50;
        SecurityException secEx = new SecurityException("not allowed");
        when(delegate.createServerSocket(port, backlog)).thenThrow(secEx);
        SecurityException thrown = assertThrows(SecurityException.class, () -> factory.createServerSocket(port, backlog), "SecurityException should be propagated unchanged");
        assertSame(secEx, thrown);
        verify(delegate, times(1)).createServerSocket(port, backlog);
        verifyNoInteractions(parameters);
    }

    /* --------------------------------------------------------------------- *
     *  Delegate unchecked RuntimeException propagation                        *
     * --------------------------------------------------------------------- */
    @Test
    void createServerSocket_delegateThrowsUncheckedRuntimeException_propagates() throws IOException {
        int port = 8443;
        int backlog = 50;
        RuntimeException unchecked = new RuntimeException("unchecked bug");
        when(delegate.createServerSocket(port, backlog)).thenThrow(unchecked);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> factory.createServerSocket(port, backlog), "Unchecked RuntimeException should be propagated unchanged");
        assertSame(unchecked, thrown);
        verify(delegate, times(1)).createServerSocket(port, backlog);
        verifyNoInteractions(parameters);
    }

    /* --------------------------------------------------------------------- *
     *  Delegate returns null socket (leads to NullPointerException)          *
     * --------------------------------------------------------------------- */
    @Test
    void createServerSocket_delegateReturnsNull_throwsNullPointerException() throws IOException {
        int port = 8443;
        int backlog = 50;
        when(delegate.createServerSocket(port, backlog)).thenReturn(null);
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> factory.createServerSocket(port, backlog), "Null socket from delegate should cause NullPointerException");
        verify(delegate, times(1)).createServerSocket(port, backlog);
        verifyNoInteractions(parameters);
    }

    /* --------------------------------------------------------------------- *
     *  Specific IOException subclass (BindException) propagation             *
     * --------------------------------------------------------------------- */
    @Test
    void createServerSocket_delegateThrowsBindException_propagates() throws IOException {
        int port = 8443;
        int backlog = 50;
        BindException bindEx = new BindException("address already in use");
        when(delegate.createServerSocket(port, backlog)).thenThrow(bindEx);
        BindException thrown = assertThrows(BindException.class, () -> factory.createServerSocket(port, backlog), "BindException should be propagated unchanged");
        assertSame(bindEx, thrown);
        verify(delegate, times(1)).createServerSocket(port, backlog);
        verifyNoInteractions(parameters);
    }

//     @Override
//     public ServerSocket createServerSocket() throws IOException {
//         ServerSocket socket = delegate.createServerSocket();
//         return configureAndReturn(socket);
//     }

//     @Override
//     public ServerSocket createServerSocket(int port) throws IOException {
//         ServerSocket socket = delegate.createServerSocket(port);
//         return configureAndReturn(socket);
//     }

//     @Override
//     public ServerSocket createServerSocket(int port, int backlog) throws IOException {
//         ServerSocket socket = delegate.createServerSocket(port, backlog);
//         return configureAndReturn(socket);
//     }

//     @Override
//     public ServerSocket createServerSocket(int port, int backlog, InetAddress ifAddress) throws IOException {
//         ServerSocket socket = delegate.createServerSocket(port, backlog, ifAddress);
//         return configureAndReturn(socket);
//     }
}