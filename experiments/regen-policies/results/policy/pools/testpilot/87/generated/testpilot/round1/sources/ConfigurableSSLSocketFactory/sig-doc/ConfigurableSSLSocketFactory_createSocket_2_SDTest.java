package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.SSLSocket;
import java.net.InetAddress;
import java.net.Socket;

/**
 * Tests for {@link ConfigurableSSLSocketFactory#createSocket(java.net.InetAddress, int)}.
 */
public class ConfigurableSSLSocketFactory_createSocket_2_SDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange – prepare a mock SSLContext that returns a mock SSLSocketFactory
        InetAddress host = InetAddress.getByName("127.0.0.1");
        int port = 12345;

        SSLSocket mockSocket = Mockito.mock(SSLSocket.class);
        SSLSocketFactory mockFactory = Mockito.mock(SSLSocketFactory.class);
        Mockito.when(mockFactory.createSocket(host, port)).thenReturn(mockSocket);

        SSLContext mockContext = Mockito.mock(SSLContext.class);
        Mockito.when(mockContext.getSocketFactory()).thenReturn(mockFactory);

        // Create the factory under test and inject the mocked SSLContext
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();

        // ConfigurableSSLSocketFactory does not expose a public setter for the SSLContext,
        // so we set the private field via reflection.
        java.lang.reflect.Field ctxField = ConfigurableSSLSocketFactory.class.getDeclaredField("sslContext");
        ctxField.setAccessible(true);
        ctxField.set(factory, mockContext);

        // Act – invoke the method under test
        Socket result = factory.createSocket(host, port);

        // Assert – the returned socket should be the mock we prepared
        assertSame("The socket returned by createSocket should be the one supplied by the mock SSLSocketFactory",
                mockSocket, result);

        // Verify that the underlying SSLSocketFactory was called exactly once with the expected arguments
        Mockito.verify(mockFactory, Mockito.times(1)).createSocket(host, port);
    }
}
