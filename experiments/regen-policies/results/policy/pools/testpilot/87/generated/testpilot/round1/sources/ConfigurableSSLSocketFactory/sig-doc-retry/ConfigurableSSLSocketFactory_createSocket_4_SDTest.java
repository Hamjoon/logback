package ch.qos.logback.core.net.ssl;

import org.junit.Test;

import javax.net.ssl.SSLSocketFactory;
import java.net.Socket;

import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.*;

public class ConfigurableSSLSocketFactory_createSocket_4_SDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange
        String host = "example.com";
        int port = 443;

        // Mock the underlying SSLSocketFactory and the Socket it should return
        SSLSocketFactory mockDefaultFactory = mock(SSLSocketFactory.class);
        Socket mockSocket = mock(Socket.class);
        when(mockDefaultFactory.createSocket(host, port)).thenReturn(mockSocket);

        // Mock the SSLParametersConfiguration required by the constructor
        SSLParametersConfiguration mockConfig = mock(SSLParametersConfiguration.class);

        // Create the ConfigurableSSLSocketFactory instance using the constructor that
        // accepts the configuration and the default factory
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(mockConfig, mockDefaultFactory);

        // Act
        Socket result = factory.createSocket(host, port);

        // Assert
        assertSame(
                "The socket returned by createSocket should be the one provided by the mocked default factory",
                mockSocket,
                result
        );

        // Verify that the mock default factory was called exactly once with the expected arguments
        verify(mockDefaultFactory, times(1)).createSocket(host, port);
        verifyNoMoreInteractions(mockDefaultFactory);
    }
}
