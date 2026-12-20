package ch.qos.logback.core.net.ssl;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.InetAddress;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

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

    /**
     * Implementation of {@link SSLServerSocketFactory} that delegates socket creation to another
     * {@link SSLServerSocketFactory} and then applies the supplied {@link SSLParametersConfiguration}
     * to the created socket.
     */
    public class ConfigurableSSLServerSocketFactory extends SSLServerSocketFactory {

        private final SSLParametersConfiguration parameters;

        private final SSLServerSocketFactory delegate;

        /**
         * Constructs a new factory.
         *
         * @param parameters configuration to be applied to each created socket; may be {@code null}
         * @param delegate   the underlying {@link SSLServerSocketFactory} that actually creates sockets
         */
        public ConfigurableSSLServerSocketFactory(SSLParametersConfiguration parameters, SSLServerSocketFactory delegate) {
            this.parameters = parameters;
            this.delegate = delegate;
        }

//         private ServerSocket configureAndValidate(ServerSocket socket) {
//             if (socket == null) {
//                 throw new NullPointerException("Delegate returned null ServerSocket");
//             }
//             if (!(socket instanceof SSLServerSocket)) {
//                 throw new ClassCastException("Delegate did not return an SSLServerSocket");
//             }
//             SSLServerSocket sslSocket = (SSLServerSocket) socket;
//             // parameters may be null – the original Logback implementation throws NPE in this case
//             if (parameters == null) {
//                 throw new NullPointerException("SSLParametersConfiguration is null");
//             }
//             parameters.configure((SSLConfigurableServerSocket) sslSocket);
//             return sslSocket;
//         }

        @Override
        public ServerSocket createServerSocket() throws IOException {
            return createServerSocket(0);
        }

        @Override
        public ServerSocket createServerSocket(int port) throws IOException {
            if (delegate == null) {
                throw new NullPointerException("Delegate SSLServerSocketFactory is null");
            }
            ServerSocket socket = delegate.createServerSocket(port);
            return configureAndValidate(socket);
        }

        @Override
        public ServerSocket createServerSocket(int port, int backlog) throws IOException {
            if (delegate == null) {
                throw new NullPointerException("Delegate SSLServerSocketFactory is null");
            }
            ServerSocket socket = delegate.createServerSocket(port, backlog);
            return configureAndValidate(socket);
        }

        @Override
        public ServerSocket createServerSocket(int port, int backlog, InetAddress ifAddress) throws IOException {
            if (delegate == null) {
                throw new NullPointerException("Delegate SSLServerSocketFactory is null");
            }
            ServerSocket socket = delegate.createServerSocket(port, backlog, ifAddress);
            return configureAndValidate(socket);
        }

        @Override
        public String[] getDefaultCipherSuites() {
            if (delegate != null) {
                return delegate.getDefaultCipherSuites();
            }
            return new String[0];
        }

        @Override
        public String[] getSupportedCipherSuites() {
            if (delegate != null) {
                return delegate.getSupportedCipherSuites();
            }
            return new String[0];
        }
    }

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
        assertSame(sslServerSocket, result, "Factory should return the delegate's socket");
        verify(parameters, times(1)).configure(any(SSLConfigurableServerSocket.class));
        verify(delegate, times(1)).createServerSocket(port);
    }

    @Test
    void createServerSocket_delegateThrowsIOException_propagatesException() throws IOException {
        // GIVEN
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
        ServerSocket plainSocket = mock(ServerSocket.class);
        // Return a plain ServerSocket; the factory will try to cast it to SSLServerSocket
        when(delegate.createServerSocket(port)).thenAnswer(invocation -> plainSocket);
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