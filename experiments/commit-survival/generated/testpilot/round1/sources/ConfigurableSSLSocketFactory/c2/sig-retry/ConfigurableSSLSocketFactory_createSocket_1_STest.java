package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.SSLSocket;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.Socket;

/**
 * Tests for {@link ConfigurableSSLSocketFactory#createSocket(InetAddress, int, InetAddress, int)}.
 */
public class ConfigurableSSLSocketFactory_createSocket_1_STest {

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange – prepare the arguments
        InetAddress remoteAddress = InetAddress.getByName("127.0.0.1");
        int remotePort = 443;
        InetAddress localAddress = InetAddress.getByName("127.0.0.1");
        int localPort = 0;

        // Mock the SSLContext hierarchy
        SSLContext mockSslContext = Mockito.mock(SSLContext.class);
        SSLSocketFactory mockFactory = Mockito.mock(SSLSocketFactory.class);
        SSLSocket mockSocket = Mockito.mock(SSLSocket.class);

        // Define the behaviour of the mocks
        Mockito.when(mockSslContext.getSocketFactory()).thenReturn(mockFactory);
        Mockito.when(mockFactory.createSocket(remoteAddress, remotePort, localAddress, localPort))
               .thenReturn(mockSocket);

        // Mock the constructor arguments required by ConfigurableSSLSocketFactory
        SSLParametersConfiguration mockParamsConfig = Mockito.mock(SSLParametersConfiguration.class);
        SSLSocketFactory defaultFactory = Mockito.mock(SSLSocketFactory.class);

        // Create the factory under test using the required constructor
        ConfigurableSSLSocketFactory factory =
                new ConfigurableSSLSocketFactory(mockParamsConfig, defaultFactory);

        // Inject the mocked SSLContext via reflection (the field is private)
        Field sslContextField = ConfigurableSSLSocketFactory.class.getDeclaredField("sslContext");
        sslContextField.setAccessible(true);
        sslContextField.set(factory, mockSslContext);

        // Act – invoke the method under test
        Socket result = factory.createSocket(remoteAddress, remotePort, localAddress, localPort);

        // Assert – the socket returned must be the one supplied by the mocked SSLSocketFactory
        assertSame("The socket returned by createSocket should be the one from the underlying SSLSocketFactory",
                   mockSocket, result);

        // Verify that delegation happened with the exact parameters
        Mockito.verify(mockFactory, Mockito.times(1))
               .createSocket(remoteAddress, remotePort, localAddress, localPort);
    }
}
