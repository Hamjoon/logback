package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import java.net.InetAddress;
import java.net.Socket;

/**
 * Tests for {@link ConfigurableSSLSocketFactory#createSocket(java.net.InetAddress, int)}.
 */
public class ConfigurableSSLSocketFactory_createSocket_2_SDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange
        InetAddress host = InetAddress.getByName("127.0.0.1");
        int port = 8443;

        // Mock the low‑level socket that the factory should return.
        Socket mockSocket = Mockito.mock(Socket.class);

        // Mock the SSLSocketFactory that the SSLContext will provide.
        SSLSocketFactory mockSslSocketFactory = Mockito.mock(SSLSocketFactory.class);
        Mockito.when(mockSslSocketFactory.createSocket(host, port)).thenReturn(mockSocket);

        // Mock the SSLContext to return our mocked SSLSocketFactory.
        SSLContext mockSslContext = Mockito.mock(SSLContext.class);
        Mockito.when(mockSslContext.getSocketFactory()).thenReturn(mockSslSocketFactory);

        // Create the ConfigurableSSLSocketFactory under test and inject the mocked SSLContext.
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();
        // The class provides a public setter for the SSLContext; if it didn't, reflection would be required.
        factory.setSslContext(mockSslContext);

        // Act
        Socket result = factory.createSocket(host, port);

        // Assert
        assertThat("The socket returned by the factory should be the one supplied by the mocked SSLSocketFactory",
                result, sameInstance(mockSocket));

        // Verify that the underlying SSLSocketFactory was invoked exactly once with the expected arguments.
        Mockito.verify(mockSslSocketFactory, Mockito.times(1)).createSocket(host, port);
    }
}
