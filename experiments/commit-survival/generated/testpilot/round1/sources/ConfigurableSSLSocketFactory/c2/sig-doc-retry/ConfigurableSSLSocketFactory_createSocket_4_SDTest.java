package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import java.net.Socket;

/**
 * Tests for {@link ConfigurableSSLSocketFactory#createSocket(String, int)}.
 */
public class ConfigurableSSLSocketFactory_createSocket_4_SDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange
        final String host = "example.com";
        final int port = 443;

        // Mock the SSLContext hierarchy
        SSLContext mockContext = Mockito.mock(SSLContext.class);
        SSLSocketFactory mockFactory = Mockito.mock(SSLSocketFactory.class);
        Socket mockSocket = Mockito.mock(Socket.class);

        Mockito.when(mockContext.getSocketFactory()).thenReturn(mockFactory);
        Mockito.when(mockFactory.createSocket(host, port)).thenReturn(mockSocket);

        // Mock the additional constructor dependencies
        SSLParametersConfiguration mockConfig = Mockito.mock(SSLParametersConfiguration.class);
        SSLSocketFactory delegateFactory = Mockito.mock(SSLSocketFactory.class);

        // Instance under test – use the constructor that requires the two arguments
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(mockConfig, delegateFactory);

        // Inject the mocked SSLContext via reflection (ConfigurableSSLSocketFactory does not expose a public setter)
        java.lang.reflect.Field sslContextField = ConfigurableSSLSocketFactory.class.getDeclaredField("sslContext");
        sslContextField.setAccessible(true);
        sslContextField.set(factory, mockContext);

        // Act
        Socket result = factory.createSocket(host, port);

        // Assert
        assertSame(
                "The socket returned by createSocket should be the one provided by the underlying SSLSocketFactory",
                mockSocket,
                result);
        Mockito.verify(mockFactory, Mockito.times(1)).createSocket(host, port);
    }
}
