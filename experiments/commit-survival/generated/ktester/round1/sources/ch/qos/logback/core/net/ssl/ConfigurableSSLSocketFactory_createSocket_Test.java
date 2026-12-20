package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.net.InetAddress;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.net.Socket;
import java.net.UnknownHostException;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigurableSSLSocketFactory_createSocket_Test {

    // --------------------------------------------------------------------- //
    @Mock
    SSLParametersConfiguration parameters;

    @Mock
    SSLSocketFactory delegate;

    @Mock
    SSLSocket createdSocket;

    // --------------------------------------------------------------------- //
    ConfigurableSSLSocketFactory factory;

    // --------------------------------------------------------------------- //
    InetAddress remoteAddress;

    InetAddress localAddress;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Initialise the factory with the mocked collaborators.
        factory = new ConfigurableSSLSocketFactory(parameters, delegate);
        // Prepare simple InetAddress instances – they can be real objects because
        // the factory never dereferences them; they are only passed through.
        remoteAddress = InetAddress.getByName("127.0.0.1");
        localAddress = InetAddress.getByName("127.0.0.2");
        // Default stub: delegate returns the mocked SSLSocket for the "happy path".
        when(delegate.createSocket(remoteAddress, 443, localAddress, 0)).thenReturn(createdSocket);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(parameters, delegate, createdSocket);
    }

    @Test
    void createSocket_delegatesCreation_andConfiguresParameters() throws IOException {
        // ----------------------------------------------------------------- //
        // Given – the factory is already set up in @BeforeEach
        // ----------------------------------------------------------------- //
        // ----------------------------------------------------------------- //
        // When – invoke the method under test
        // ----------------------------------------------------------------- //
        Socket result = factory.createSocket(remoteAddress, 443, localAddress, 0);
        // ----------------------------------------------------------------- //
        // Then – verify behaviour
        // ----------------------------------------------------------------- //
        // The socket returned should be the one produced by the delegate.
        assertSame(createdSocket, result, "Factory should return the socket created by the delegate");
        // Verify that the delegate was called with the exact arguments.
        verify(delegate, times(1)).createSocket(remoteAddress, 443, localAddress, 0);
        // Verify that the SSLParametersConfiguration was asked to configure the socket.
        // The concrete type passed to configure is SSLConfigurableSocket; we only need
        // to check that an instance of that type (or a subclass) was supplied.
        verify(parameters, times(1)).configure(argThat(arg -> arg != null && arg.getClass().getSimpleName().equals("SSLConfigurableSocket")));
    }

    // --------------------------------------------------------------------- //
    @Test
    void createSocket_nullLocalAddress_propagatesNullPointerException() throws IOException {
        // Arrange – stub the delegate to throw NPE when local address is null
        when(delegate.createSocket(remoteAddress, 443, null, 0)).thenThrow(new NullPointerException("localAddress is null"));
        // Act & Assert – the factory must propagate the NPE
        NullPointerException npe = assertThrows(NullPointerException.class, () -> factory.createSocket(remoteAddress, 443, null, 0), "Factory should propagate NullPointerException from delegate");
        assertEquals("localAddress is null", npe.getMessage());
        // Ensure that the parameters configuration is NOT invoked after the failure.
        verify(parameters, never()).configure(any());
    }

    // --------------------------------------------------------------------- //
    @Test
    void createSocket_delegateThrowsIOException_propagatesIOException() throws IOException {
        // Arrange – stub the delegate to throw an IOException
        when(delegate.createSocket(remoteAddress, 443, localAddress, 0)).thenThrow(new IOException("network unreachable"));
        // Act & Assert – the factory must propagate the IOException
        IOException ioe = assertThrows(IOException.class, () -> factory.createSocket(remoteAddress, 443, localAddress, 0), "Factory should propagate IOException from delegate");
        assertEquals("network unreachable", ioe.getMessage());
        // No configuration should happen when socket creation fails.
        verify(parameters, never()).configure(any());
    }
}