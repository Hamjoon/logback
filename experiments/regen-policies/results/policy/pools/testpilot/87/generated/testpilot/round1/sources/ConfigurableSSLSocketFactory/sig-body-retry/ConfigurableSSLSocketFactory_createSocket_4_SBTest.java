package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.net.Socket;

/**
 * Tests {@link ConfigurableSSLSocketFactory#createSocket(String, int)}.
 */
public class ConfigurableSSLSocketFactory_createSocket_4_SBTest {

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange
        final String host = "example.com";
        final int port = 443;

        // Mock the delegate SSLSocketFactory and the SSLSocket it returns
        SSLSocketFactory delegate = Mockito.mock(SSLSocketFactory.class);
        SSLSocket mockSocket = Mockito.mock(SSLSocket.class);
        Mockito.when(delegate.createSocket(host, port)).thenReturn(mockSocket);

        // Mock the SSLParametersConfiguration that should be asked to configure the socket
        SSLParametersConfiguration parameters = Mockito.mock(SSLParametersConfiguration.class);

        // Create the factory under test using the constructor that accepts the two collaborators
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(parameters, delegate);

        // Act
        Socket result = factory.createSocket(host, port);

        // Assert
        // The socket returned by the factory must be the same instance the delegate produced
        assertSame("Factory should return the socket created by the delegate", mockSocket, result);

        // The parameters object must have been asked to configure the socket
        Mockito.verify(parameters, Mockito.times(1))
               .configure(Mockito.argThat(arg -> arg instanceof SSLConfigurableSocket));
    }
}
