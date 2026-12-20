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
 * Tests the {@link ConfigurableSSLSocketFactory#createSocket(InetAddress, int)} method.
 * The test replaces the internal {@code SSLContext} with a Mockito mock and verifies
 * that the socket returned by the underlying {@code SSLSocketFactory} is the one
 * returned by {@code ConfigurableSSLSocketFactory#createSocket}.
 */
public class ConfigurableSSLSocketFactory_createSocket_2_STest {

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange ------------------------------------------------------------
        // Mock objects
        SSLContext mockContext = Mockito.mock(SSLContext.class);
        SSLSocketFactory mockFactory = Mockito.mock(SSLSocketFactory.class);
        Socket mockSocket = Mockito.mock(Socket.class);

        // Define behaviour of the mocks
        Mockito.when(mockContext.getSocketFactory()).thenReturn(mockFactory);
        InetAddress host = InetAddress.getByName("127.0.0.1");
        int port = 12345;
        Mockito.when(mockFactory.createSocket(host, port)).thenReturn(mockSocket);

        // Instance under test
        ConfigurableSSLSocketFactory factoryUnderTest = new ConfigurableSSLSocketFactory();

        // Inject the mocked SSLContext into the private field 'sslContext'
        Field ctxField = ConfigurableSSLSocketFactory.class.getDeclaredField("sslContext");
        ctxField.setAccessible(true);
        ctxField.set(factoryUnderTest, mockContext);

        // Act ----------------------------------------------------------------
        Socket result = factoryUnderTest.createSocket(host, port);

        // Assert -------------------------------------------------------------
        // The socket returned should be the mock we configured
        assertSame("The socket returned by createSocket should be the one provided by the underlying SSLSocketFactory",
                mockSocket, result);

        // Verify that the underlying factory was called exactly once with the same arguments
        Mockito.verify(mockFactory, Mockito.times(1)).createSocket(host, port);
    }
}
