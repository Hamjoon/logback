package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import org.mockito.Mockito;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

/**
 * Tests for {@link ConfigurableSSLSocketFactory#createSocket(String, int)}.
 */
public class ConfigurableSSLSocketFactory_createSocket_4_SBDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange
        final String host = "example.com";
        final int port = 443;

        // Mock the SSLSocket that the delegate will return
        SSLSocket mockSslSocket = Mockito.mock(SSLSocket.class);

        // Mock the delegate SSLSocketFactory
        SSLSocketFactory mockDelegate = Mockito.mock(SSLSocketFactory.class);
        Mockito.when(mockDelegate.createSocket(host, port)).thenReturn(mockSslSocket);

        // Mock the SSLParametersConfiguration (the object that configures the socket)
        SSLParametersConfiguration mockParameters = Mockito.mock(SSLParametersConfiguration.class);

        // Create the factory instance using the constructor that accepts the configuration and delegate
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(mockParameters, mockDelegate);

        // Act
        java.net.Socket resultSocket = factory.createSocket(host, port);

        // Assert that the socket returned is the one supplied by the delegate
        assertSame("The socket returned by createSocket should be the delegate's socket",
                mockSslSocket, resultSocket);

        // Verify that the parameters' configure method was invoked exactly once with any SSLConfigurableSocket
        Mockito.verify(mockParameters, Mockito.times(1))
                .configure(Mockito.any(SSLConfigurableSocket.class));
    }
}
