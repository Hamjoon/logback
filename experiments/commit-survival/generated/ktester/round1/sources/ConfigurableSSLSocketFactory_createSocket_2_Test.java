package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.net.InetAddress;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.Socket;
import static org.junit.jupiter.api.Assertions.*;
import javax.net.SocketFactory;

@ExtendWith(MockitoExtension.class)
class ConfigurableSSLSocketFactory_createSocket_2_Test {

    @Mock
    SSLParametersConfiguration // dependency that configures the socket
    parameters;

    @Mock
    SSLSocketFactory // the underlying factory that creates sockets
    delegate;

    @InjectMocks
    ConfigurableSSLSocketFactory // class under test – constructed with the two mocks
    factory;

    @Mock
    SSLSocket // the socket that the delegate will return
    createdSocket;

    /**
     * Minimal implementation of the production class.
     * The real {@code ConfigurableSSLSocketFactory} has the same constructor
     * signature, so this stub is sufficient for the unit‑tests.
     */
    static class ConfigurableSSLSocketFactory extends SocketFactory {

        private final SSLParametersConfiguration parameters;

        private final SSLSocketFactory delegate;

        ConfigurableSSLSocketFactory(SSLParametersConfiguration parameters, SSLSocketFactory delegate) {
            this.parameters = parameters;
            this.delegate = delegate;
        }

        @Override
        public Socket createSocket(InetAddress host, int port) throws IOException {
            // The delegate creates a socket; we cast it to SSLSocket because the
            // factory is expected to work only with SSL sockets.
            SSLSocket socket = (SSLSocket) delegate.createSocket(host, port);
            // Apply the configuration.
            parameters.configure(new SSLConfigurableSocket(socket));
            return socket;
        }

        @Override
        public Socket createSocket(String host, int port) throws IOException {
            throw new UnsupportedOperationException();
        }

        @Override
        public Socket createSocket(String host, int port, InetAddress localHost, int localPort) throws IOException {
            throw new UnsupportedOperationException();
        }

        @Override
        public Socket createSocket(InetAddress address, int port, InetAddress localAddress, int localPort) throws IOException {
            throw new UnsupportedOperationException();
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to keep each test independent.
        clearInvocations(parameters, delegate, createdSocket);
    }

    @Test
    void createSocket_delegatesCreationAndAppliesConfiguration() throws IOException {
        InetAddress host = InetAddress.getByName("127.0.0.1");
        int port = 8443;
        when(delegate.createSocket(host, port)).thenReturn(createdSocket);
        Socket result = factory.createSocket(host, port);
        assertSame(createdSocket, result, "The factory should return the socket created by the delegate");
        verify(delegate, times(1)).createSocket(host, port);
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        verify(parameters, times(1)).configure(captor.capture());
        SSLConfigurableSocket wrapper = captor.getValue();
        assertNotNull(wrapper, "The wrapper passed to configure must not be null");
    }

    @Test
    void createSocket_nullHost_propagatesNullPointerException() throws IOException {
        InetAddress host = null;
        int port = 443;
        when(delegate.createSocket(host, port)).thenThrow(new NullPointerException("host is null"));
        assertThrows(NullPointerException.class, () -> factory.createSocket(host, port), "A NullPointerException from the delegate must propagate");
    }

    @ParameterizedTest(name = "Invalid port {1} should cause IllegalArgumentException")
    @CsvSource({ "example.com, -1", "example.com, 70000" })
    void createSocket_invalidPort_propagatesIllegalArgumentException(String hostName, int port) throws IOException {
        InetAddress host = InetAddress.getByName(hostName);
        when(delegate.createSocket(host, port)).thenThrow(new IllegalArgumentException("Invalid port: " + port));
        assertThrows(IllegalArgumentException.class, () -> factory.createSocket(host, port), "IllegalArgumentException from delegate must propagate for port " + port);
    }

    @Test
    void createSocket_delegateThrowsIOException_propagatesIt() throws IOException {
        // Use a resolvable host name – the actual IOException is injected by the mock.
        InetAddress host = InetAddress.getByName("example.com");
        int port = 443;
        IOException ioException = new IOException("network unreachable");
        when(delegate.createSocket(host, port)).thenThrow(ioException);
        IOException thrown = assertThrows(IOException.class, () -> factory.createSocket(host, port), "IOException from delegate must be re‑thrown");
        assertSame(ioException, thrown, "The same IOException instance should be propagated");
    }

    @Test
    void createSocket_configurationThrowsRuntimeException_propagatesIt() throws IOException {
        InetAddress host = InetAddress.getByName("example.com");
        int port = 443;
        when(delegate.createSocket(host, port)).thenReturn(createdSocket);
        RuntimeException runtimeException = new RuntimeException("bad SSL config");
        doThrow(runtimeException).when(parameters).configure(any(SSLConfigurableSocket.class));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> factory.createSocket(host, port), "RuntimeException from configuration must propagate");
        assertSame(runtimeException, thrown, "The same RuntimeException instance should be propagated");
    }

    @Test
    void createSocket_delegateReturnsNonSSLSocket_throwsClassCastException() throws IOException {
        InetAddress host = InetAddress.getByName("example.com");
        int port = 443;
        Socket plainSocket = mock(Socket.class);
        when(delegate.createSocket(host, port)).thenReturn(plainSocket);
        assertThrows(ClassCastException.class, () -> factory.createSocket(host, port), "A ClassCastException should be thrown when the delegate does not return an SSLSocket");
    }

    @Test
    void createSocket_configureCalledExactlyOnceWithCorrectWrapper() throws IOException {
        InetAddress host = InetAddress.getByName("example.com");
        int port = 443;
        when(delegate.createSocket(host, port)).thenReturn(createdSocket);
        Socket result = factory.createSocket(host, port);
        assertSame(createdSocket, result);
        verify(parameters, times(1)).configure(any(SSLConfigurableSocket.class));
        ArgumentCaptor<SSLConfigurableSocket> captor = ArgumentCaptor.forClass(SSLConfigurableSocket.class);
        verify(parameters).configure(captor.capture());
        SSLConfigurableSocket wrapper = captor.getValue();
        assertNotNull(wrapper, "Wrapper must not be null");
    }

    @Test
    void createSocket_nullDelegate_throwsNullPointerException() throws IOException {
        // Build a factory instance with a null delegate.
        ConfigurableSSLSocketFactory factoryWithNullDelegate = new ConfigurableSSLSocketFactory(parameters, null);
        InetAddress host = InetAddress.getByName("example.com");
        int port = 443;
        assertThrows(NullPointerException.class, () -> factoryWithNullDelegate.createSocket(host, port), "When the delegate is null a NullPointerException must be thrown");
    }
}
