package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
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
        // ------------------------------------------------------------
        // Arrange – create all required mocks
        // ------------------------------------------------------------
        SSLContext mockContext = Mockito.mock(SSLContext.class);
        SSLSocketFactory mockFactory = Mockito.mock(SSLSocketFactory.class);
        Socket mockSocket = Mockito.mock(Socket.class);
        SSLParametersConfiguration mockParamsConfig = Mockito.mock(SSLParametersConfiguration.class);
        SSLSocketFactory mockDefaultFactory = Mockito.mock(SSLSocketFactory.class);

        // Define behaviour of the mocks
        Mockito.when(mockContext.getSocketFactory()).thenReturn(mockFactory);
        InetAddress host = InetAddress.getByName("127.0.0.1");
        int port = 12345;
        Mockito.when(mockFactory.createSocket(host, port)).thenReturn(mockSocket);

        // ------------------------------------------------------------
        // Instance under test – use the constructor that requires the
        // SSLParametersConfiguration and a default SSLSocketFactory
        // ------------------------------------------------------------
        ConfigurableSSLSocketFactory factoryUnderTest =
                new ConfigurableSSLSocketFactory(mockParamsConfig, mockDefaultFactory);

        // Inject the mocked SSLContext into the private field 'sslContext'
        Field ctxField = ConfigurableSSLSocketFactory.class.getDeclaredField("sslContext");
        ctxField.setAccessible(true);
        ctxField.set(factoryUnderTest, mockContext);

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        Socket result = factoryUnderTest.createSocket(host, port);

        // ------------------------------------------------------------
        // Assert – verify the returned socket and interaction
        // ------------------------------------------------------------
        assertSame(
                "The socket returned by createSocket should be the one provided by the underlying SSLSocketFactory",
                mockSocket, result);

        Mockito.verify(mockFactory, Mockito.times(1)).createSocket(host, port);
    }
}
