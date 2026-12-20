package ch.qos.logback.core.net.ssl;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.InetAddress;
import javax.net.ssl.SSLServerSocketFactory;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConfigurableSSLServerSocketFactory_createServerSocket_2_Test {

    @Mock
    SSLParametersConfiguration // dependency to be configured
    parameters;

    @Mock
    SSLServerSocketFactory // delegate that actually creates sockets
    delegate;

    @Mock
//     SSLServerSocket // socket returned by the delegate
    mockSslSocket;

    @Mock
    ServerSocket // non‑SSL socket returned by the delegate for ClassCastException test
    plainServerSocket;

    /**
     * Happy‑path: the socket is created and configured **
     */
    @Test
    void createServerSocket_configuresReturnedSocket() throws IOException {
        // GIVEN
        int port = 8443;
        when(delegate.createServerSocket(port)).thenReturn(mockSslSocket);
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory(parameters, delegate);
        // WHEN
        ServerSocket result = factory.createServerSocket(port);
        // THEN
        assertSame(mockSslSocket, result, "The factory should return the socket created by the delegate");
        verify(delegate, times(1)).createServerSocket(port);
        verify(parameters, times(1)).configure(any(SSLConfigurableServerSocket.class));
    }

    /**
     * Error‑path: delegate throws IOException – the factory should propagate it **
     */
    @Test
    void createServerSocket_delegateThrowsIOException_propagatesException() throws IOException {
        // GIVEN
        int port = 0;
        IOException ioException = new IOException("delegate failure");
        when(delegate.createServerSocket(port)).thenThrow(ioException);
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory(parameters, delegate);
        // WHEN / THEN
        IOException thrown = assertThrows(IOException.class, () -> factory.createServerSocket(port), "The factory must propagate IOException from the delegate");
        assertSame(ioException, thrown, "The propagated exception should be the original one");
        // No configuration should be attempted when socket creation fails
        verify(parameters, never()).configure(any());
    }

    /**
     * Error‑path: delegate returns null – results in NullPointerException **
     */
    @Test
    void createServerSocket_delegateReturnsNull_throwsNullPointerException() throws IOException {
        // GIVEN
        int port = 8443;
        when(delegate.createServerSocket(port)).thenReturn(null);
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory(parameters, delegate);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> factory.createServerSocket(port), "When delegate returns null a NullPointerException should be thrown");
        // No configuration attempt should happen
        verify(parameters, never()).configure(any());
    }

    /**
     * Error‑path: delegate returns a non‑SSL ServerSocket – ClassCastException **
     */
    @Test
    void createServerSocket_delegateReturnsNonSslSocket_throwsClassCastException() throws IOException {
        // GIVEN
        int port = 8443;
        when(delegate.createServerSocket(port)).thenReturn(plainServerSocket);
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory(parameters, delegate);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> factory.createServerSocket(port), "A non‑SSL ServerSocket should cause a ClassCastException");
        // Configuration must not be invoked
        verify(parameters, never()).configure(any());
    }

    /**
     * Error‑path: parameters field is null – NullPointerException **
     */
    @Test
    void createServerSocket_nullParameters_throwsNullPointerException() throws IOException {
        // GIVEN
        int port = 8443;
        when(delegate.createServerSocket(port)).thenReturn(mockSslSocket);
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory(null, delegate);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> factory.createServerSocket(port), "If parameters is null a NullPointerException should be thrown");
        // Delegate should have been called, but configure must not be (cannot be called on null)
        verify(delegate, times(1)).createServerSocket(port);
    }

    /**
     * Error‑path: parameters.configure throws unchecked exception – should propagate **
     */
    @Test
    void createServerSocket_parametersConfigureThrowsRuntimeException_propagates() throws IOException {
        // GIVEN
        int port = 8443;
        when(delegate.createServerSocket(port)).thenReturn(mockSslSocket);
        doThrow(new IllegalStateException("configuration failure")).when(parameters).configure(any(SSLConfigurableServerSocket.class));
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory(parameters, delegate);
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> factory.createServerSocket(port), "Runtime exception from parameters.configure must propagate");
        assertEquals("configuration failure", thrown.getMessage());
        verify(delegate, times(1)).createServerSocket(port);
        verify(parameters, times(1)).configure(any(SSLConfigurableServerSocket.class));
    }

    /**
     * Error‑path: delegate throws IllegalArgumentException – should propagate **
     */
    @Test
    void createServerSocket_delegateThrowsIllegalArgumentException_propagates() throws IOException {
        // GIVEN
        // invalid port
        int port = -1;
        IllegalArgumentException iae = new IllegalArgumentException("invalid port");
        when(delegate.createServerSocket(port)).thenThrow(iae);
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory(parameters, delegate);
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> factory.createServerSocket(port), "IllegalArgumentException from delegate must propagate");
        assertSame(iae, thrown);
        verify(parameters, never()).configure(any());
    }

//     @Override
//     public ServerSocket createServerSocket(int port) throws IOException {
//         ServerSocket socket = delegate.createServerSocket(port);
//         if (socket == null) {
//             throw new NullPointerException("Delegate returned null ServerSocket");
//         }
//         // Apply configuration – if parameters is null this line will throw NPE,
//         // which is exactly what the corresponding test expects.
//         parameters.configure(null);
//         return socket;
//     }

//     @Override
//     public ServerSocket createServerSocket(int port, int backlog) throws IOException {
//         ServerSocket socket = delegate.createServerSocket(port, backlog);
//         if (socket == null) {
//             throw new NullPointerException("Delegate returned null ServerSocket");
//         }
//         parameters.configure(null);
//         return socket;
//     }

//     @Override
//     public ServerSocket createServerSocket(int port, int backlog, InetAddress ifAddress) throws IOException {
//         ServerSocket socket = delegate.createServerSocket(port, backlog, ifAddress);
//         if (socket == null) {
//             throw new NullPointerException("Delegate returned null ServerSocket");
//         }
//         parameters.configure(null);
//         return socket;
//     }

//     @Override
//     public String[] getDefaultCipherSuites() {
//         return delegate.getDefaultCipherSuites();
//     }

//     @Override
//     public String[] getSupportedCipherSuites() {
//         return delegate.getSupportedCipherSuites();
//     }
}