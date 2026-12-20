package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.Socket;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;

import org.mockito.Mockito;

/**
 * Tests {@link ConfigurableSSLSocketFactory#createSocket(InetAddress, int, InetAddress, int)}.
 */
public class ConfigurableSSLSocketFactory_createSocket_1_STest {

    @Test
    public void testCreateSocket() throws Exception {
        // ----- Arrange -------------------------------------------------------
        InetAddress remoteAddr = InetAddress.getByName("127.0.0.1");
        int remotePort = 443;
        InetAddress localAddr = InetAddress.getByName("127.0.0.1");
        int localPort = 0;

        // Mock the SSLContext hierarchy
        SSLContext mockContext = Mockito.mock(SSLContext.class);
        SSLSocketFactory mockFactory = Mockito.mock(SSLSocketFactory.class);
        Socket mockSocket = Mockito.mock(Socket.class);

        Mockito.when(mockContext.getSocketFactory()).thenReturn(mockFactory);
        Mockito.when(mockFactory.createSocket(remoteAddr, remotePort, localAddr, localPort))
               .thenReturn(mockSocket);

        // Mock the SSLParametersConfiguration required by the constructor
        SSLParametersConfiguration mockConfig = Mockito.mock(SSLParametersConfiguration.class);

        // Instance under test – use the constructor that requires the two arguments
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(mockConfig, mockFactory);

        // Inject the mocked SSLContext into the factory (the field is private)
        Field ctxField = ConfigurableSSLSocketFactory.class.getDeclaredField("sslContext");
        ctxField.setAccessible(true);
        ctxField.set(factory, mockContext);

        // ----- Act -----------------------------------------------------------
        Socket result = factory.createSocket(remoteAddr, remotePort, localAddr, localPort);

        // ----- Assert --------------------------------------------------------
        assertSame(
                "The socket returned by the factory must be the one supplied by the underlying SSLSocketFactory",
                mockSocket, result);
        Mockito.verify(mockFactory).createSocket(remoteAddr, remotePort, localAddr, localPort);
    }
}
