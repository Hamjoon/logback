package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.Socket;

/**
 * Tests for {@link ConfigurableSSLSocketFactory#createSocket(InetAddress, int, InetAddress, int)}.
 */
public class ConfigurableSSLSocketFactory_createSocket_1_SDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // ----- arrange -------------------------------------------------------
        InetAddress remoteAddress = InetAddress.getByName("1.2.3.4");
        int remotePort = 1234;
        InetAddress localAddress = InetAddress.getByName("5.6.7.8");
        int localPort = 5678;

        // mock the delegate SSLSocketFactory and the socket it should return
        SSLSocket mockSocket = Mockito.mock(SSLSocket.class);
        SSLSocketFactory mockDelegate = Mockito.mock(SSLSocketFactory.class);
        Mockito.when(mockDelegate.createSocket(remoteAddress, remotePort, localAddress, localPort))
               .thenReturn(mockSocket);

        // create the factory under test
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();

        // inject the mock delegate into the private field of ConfigurableSSLSocketFactory
        Field delegateField = null;
        for (Field f : ConfigurableSSLSocketFactory.class.getDeclaredFields()) {
            if (SSLSocketFactory.class.isAssignableFrom(f.getType())) {
                delegateField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the SSLSocketFactory delegate field in ConfigurableSSLSocketFactory", delegateField);
        delegateField.setAccessible(true);
        delegateField.set(factory, mockDelegate);

        // ----- act -----------------------------------------------------------
        Socket result = factory.createSocket(remoteAddress, remotePort, localAddress, localPort);

        // ----- assert --------------------------------------------------------
        assertSame("The socket returned by ConfigurableSSLSocketFactory should be the one supplied by the delegate",
                mockSocket, result);
        Mockito.verify(mockDelegate).createSocket(remoteAddress, remotePort, localAddress, localPort);
    }
}
