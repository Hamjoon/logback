package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.net.ServerSocket;

/**
 * Tests for {@link ConfigurableSSLServerSocketFactory#createServerSocket(int)}.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_3_SDTest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // Arrange
        final int port = 12345;

        // Mock the SSL infrastructure
        SSLParametersConfiguration mockConfig = Mockito.mock(SSLParametersConfiguration.class);
        SSLServerSocketFactory mockSslFactory = Mockito.mock(SSLServerSocketFactory.class);
        SSLServerSocket mockSslServerSocket = Mockito.mock(SSLServerSocket.class);

        Mockito.when(mockSslFactory.createServerSocket(port)).thenReturn(mockSslServerSocket);

        // Create the factory under test with the mocked dependencies
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(mockConfig, mockSslFactory);

        // Act
        ServerSocket result = factory.createServerSocket(port);

        // Assert
        assertSame("The socket returned by createServerSocket should be the mocked SSLServerSocket",
                mockSslServerSocket, result);
        Mockito.verify(mockSslFactory, Mockito.times(1)).createServerSocket(port);
    }
}
