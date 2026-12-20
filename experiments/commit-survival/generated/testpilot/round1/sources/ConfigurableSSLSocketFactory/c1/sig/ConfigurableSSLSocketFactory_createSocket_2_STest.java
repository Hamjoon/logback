package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.Socket;

/**
 * Tests the {@code ConfigurableSSLSocketFactory#createSocket(InetAddress, int)} method.
 * The test injects a mocked {@link SSLContext} that returns a mocked {@link SSLSocketFactory},
 * which in turn returns a mocked {@link Socket}. The test verifies that the socket returned
 * by {@code ConfigurableSSLSocketFactory} is exactly the one supplied by the underlying
 * {@code SSLSocketFactory} and that the delegation occurs with the correct arguments.
 */
public class ConfigurableSSLSocketFactory_createSocket_2_STest {

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange: prepare test data and mocks
        InetAddress host = InetAddress.getByName("127.0.0.1");
        int port = 12345;

        Socket mockSocket = Mockito.mock(Socket.class);
        SSLSocketFactory mockSslSocketFactory = Mockito.mock(SSLSocketFactory.class);
        Mockito.when(mockSslSocketFactory.createSocket(host, port)).thenReturn(mockSocket);

        SSLContext mockSslContext = Mockito.mock(SSLContext.class);
        Mockito.when(mockSslContext.getSocketFactory()).thenReturn(mockSslSocketFactory);

        // Create the factory under test and inject the mocked SSLContext via reflection
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();
        Field sslContextField = ConfigurableSSLSocketFactory.class.getDeclaredField("sslContext");
        sslContextField.setAccessible(true);
        sslContextField.set(factory, mockSslContext);

        // Act: invoke the method under test
        Socket resultSocket = factory.createSocket(host, port);

        // Assert: the returned socket is the mock we prepared
        assertSame("The socket returned by ConfigurableSSLSocketFactory should be the one provided by the underlying SSLSocketFactory",
                mockSocket, resultSocket);

        // Verify that delegation happened exactly once with the correct arguments
        Mockito.verify(mockSslSocketFactory, Mockito.times(1)).createSocket(host, port);
    }
}
