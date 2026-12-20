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
public class ConfigurableSSLSocketFactory_createSocket_4_STest {

    @Test
    public void testCreateSocket() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        final String host = "example.com";
        final int port = 443;
        final String[] expectedCiphers = {"TLS_RSA_WITH_AES_128_CBC_SHA"};
        final String[] expectedProtocols = {"TLSv1.2"};

        // Mock the SSLSocket that will be returned by the delegate factory.
        SSLSocket mockSslSocket = Mockito.mock(SSLSocket.class);

        // Mock the delegate SSLSocketFactory and make it return the mocked socket.
        SSLSocketFactory mockDelegate = Mockito.mock(SSLSocketFactory.class);
        Mockito.when(mockDelegate.createSocket(host, port)).thenReturn(mockSslSocket);

        // Prepare the SSLParametersConfiguration with the desired settings.
        SSLParametersConfiguration parameters = new SSLParametersConfiguration();
        parameters.setEnabledCipherSuites(expectedCiphers);
        parameters.setEnabledProtocols(expectedProtocols);

        // Create the ConfigurableSSLSocketFactory using the mocked delegate and the
        // parameters we just configured.
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(parameters, mockDelegate);

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        Socket actualSocket = factory.createSocket(host, port);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // The socket returned by the factory must be the one supplied by the delegate.
        assertSame("Factory should return the socket produced by the delegate", mockSslSocket, actualSocket);

        // Verify that the delegate's createSocket method was invoked with the correct arguments.
        Mockito.verify(mockDelegate).createSocket(host, port);

        // Verify that the socket was configured with the expected cipher suites and protocols.
        Mockito.verify(mockSslSocket).setEnabledCipherSuites(expectedCiphers);
        Mockito.verify(mockSslSocket).setEnabledProtocols(expectedProtocols);
    }
}
