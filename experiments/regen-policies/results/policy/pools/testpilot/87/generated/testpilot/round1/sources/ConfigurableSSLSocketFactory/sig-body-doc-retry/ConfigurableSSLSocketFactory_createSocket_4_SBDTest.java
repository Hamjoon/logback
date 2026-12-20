package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.net.Socket;
import java.net.UnknownHostException;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit test for {@link ConfigurableSSLSocketFactory#createSocket(String, int)}.
 *
 * The test verifies that:
 * <ul>
 *   <li>The delegate {@link SSLSocketFactory} is invoked with the correct host and port.</li>
 *   <li>The socket returned by the delegate is the one returned by the factory.</li>
 *   <li>The {@link SSLParametersConfiguration} is asked to configure a
 *       {@link ConfigurableSSLSocketFactory.SSLConfigurableSocket} that wraps the
 *       delegate‑created socket.</li>
 * </ul>
 */
public class ConfigurableSSLSocketFactory_createSocket_4_SBDTest {

    @Test
    public void testCreateSocket() throws IOException, UnknownHostException {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        final String host = "example.com";
        final int port = 443;

        // Mock collaborators
        SSLSocketFactory mockDelegate = mock(SSLSocketFactory.class);
        SSLParametersConfiguration mockParameters = mock(SSLParametersConfiguration.class);
        SSLSocket mockSocket = mock(SSLSocket.class);

        // The delegate should return our mocked SSLSocket
        when(mockDelegate.createSocket(host, port)).thenReturn(mockSocket);

        // Create the factory under test, injecting the mocks via the public ctor
        ConfigurableSSLSocketFactory factory =
                new ConfigurableSSLSocketFactory(mockParameters, mockDelegate);

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        Socket result = factory.createSocket(host, port);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // The factory must return exactly the socket produced by the delegate
        assertSame("Factory should return the socket created by the delegate",
                mockSocket, result);

        // Verify delegate interaction
        verify(mockDelegate, times(1)).createSocket(host, port);

        // Capture the argument passed to SSLParametersConfiguration.configure(...)
        ArgumentCaptor<ConfigurableSSLSocketFactory.SSLConfigurableSocket> captor =
                ArgumentCaptor.forClass(ConfigurableSSLSocketFactory.SSLConfigurableSocket.class);
        verify(mockParameters, times(1)).configure(captor.capture());

        ConfigurableSSLSocketFactory.SSLConfigurableSocket captured = captor.getValue();
        assertNotNull("Captured SSLConfigurableSocket must not be null", captured);

        // The wrapper must delegate to the same SSLSocket instance returned by the delegate.
        // The inner class provides a getSocket() accessor for testing purposes.
        assertSame("SSLConfigurableSocket should wrap the socket returned by the delegate",
                mockSocket, captured.getSocket());
    }
}
