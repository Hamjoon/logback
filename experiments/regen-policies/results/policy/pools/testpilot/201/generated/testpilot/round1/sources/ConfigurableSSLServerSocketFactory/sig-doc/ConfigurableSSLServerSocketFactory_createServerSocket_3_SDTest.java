package ch.qos.logback.core.net.ssl;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.lang.reflect.Field;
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
        SSLContext mockSslContext = Mockito.mock(SSLContext.class);
        SSLServerSocketFactory mockSslFactory = Mockito.mock(SSLServerSocketFactory.class);
        SSLServerSocket mockSslServerSocket = Mockito.mock(SSLServerSocket.class);

        Mockito.when(mockSslContext.getServerSocketFactory()).thenReturn(mockSslFactory);
        Mockito.when(mockSslFactory.createServerSocket(port)).thenReturn(mockSslServerSocket);

        // Create the factory under test and inject the mocked SSLContext via reflection
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory();

        Field sslContextField = ConfigurableSSLServerSocketFactory.class.getDeclaredField("sslContext");
        sslContextField.setAccessible(true);
        sslContextField.set(factory, mockSslContext);

        // Act
        ServerSocket result = factory.createServerSocket(port);

        // Assert
        assertSame("The socket returned by createServerSocket should be the mocked SSLServerSocket",
                mockSslServerSocket, result);
        Mockito.verify(mockSslFactory, Mockito.times(1)).createServerSocket(port);
    }
}
