package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import java.lang.reflect.Field;
import java.net.Socket;

/**
 * Tests for {@link ConfigurableSSLSocketFactory#createSocket(String, int)}.
 */
public class ConfigurableSSLSocketFactory_createSocket_4_STest {

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange – create mocks for SSLContext, its SSLSocketFactory and the resulting Socket
        SSLContext mockSslContext = Mockito.mock(SSLContext.class);
        SSLSocketFactory mockSslSocketFactory = Mockito.mock(SSLSocketFactory.class);
        Socket mockSocket = Mockito.mock(Socket.class);

        // Define behaviour of the mocks
        Mockito.when(mockSslContext.getSocketFactory()).thenReturn(mockSslSocketFactory);
        Mockito.when(mockSslSocketFactory.createSocket("example.com", 1234)).thenReturn(mockSocket);

        // Create the factory under test and inject the mocked SSLContext via reflection
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();
        Field sslContextField = ConfigurableSSLSocketFactory.class.getDeclaredField("sslContext");
        sslContextField.setAccessible(true);
        sslContextField.set(factory, mockSslContext);

        // Act – invoke the method under test
        Socket result = factory.createSocket("example.com", 1234);

        // Assert – the returned socket is the mock and the delegation happened correctly
        assertSame("Factory should return the socket produced by the injected SSLSocketFactory",
                mockSocket, result);
        Mockito.verify(mockSslSocketFactory).createSocket("example.com", 1234);
    }
}
