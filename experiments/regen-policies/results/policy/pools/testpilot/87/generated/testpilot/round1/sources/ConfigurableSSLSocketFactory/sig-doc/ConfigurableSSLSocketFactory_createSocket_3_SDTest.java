package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;

/**
 * Unit test for {@link ConfigurableSSLSocketFactory#createSocket(String, int, InetAddress, int)}.
 * <p>
 * The test replaces the internal {@code socketFactory} field with a Mockito mock and verifies that
 * the call is delegated correctly and that the returned {@link Socket} instance is the one produced
 * by the mock.
 * </p>
 */
public class ConfigurableSSLSocketFactory_createSocket_3_SDTest {

    @Test
    public void testCreateSocket() throws IOException, UnknownHostException, NoSuchFieldException, IllegalAccessException {
        // Arrange – test data
        String host = "example.com";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 0;

        // Mock the underlying SSLSocketFactory and the Socket it should return
        SSLSocketFactory mockUnderlyingFactory = mock(SSLSocketFactory.class);
        Socket mockSocket = mock(Socket.class);
        when(mockUnderlyingFactory.createSocket(host, port, localHost, localPort)).thenReturn(mockSocket);

        // Create the ConfigurableSSLSocketFactory under test
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();

        // Inject the mock SSLSocketFactory into the private 'socketFactory' field
        Field socketFactoryField = ConfigurableSSLSocketFactory.class.getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        socketFactoryField.set(factory, mockUnderlyingFactory);

        // Act – invoke the method under test
        Socket result = factory.createSocket(host, port, localHost, localPort);

        // Assert – the returned socket is the mock and the delegate was called correctly
        assertSame("The socket returned by createSocket should be the one supplied by the underlying factory",
                mockSocket, result);
        verify(mockUnderlyingFactory, times(1))
                .createSocket(host, port, localHost, localPort);
    }
}
