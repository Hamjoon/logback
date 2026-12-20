package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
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

        // mock the SSLParametersConfiguration required by the constructor
        SSLParametersConfiguration mockConfig = Mockito.mock(SSLParametersConfiguration.class);

        // create the factory under test using the constructor that requires the two arguments
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(mockConfig, mockDelegate);

        // ----- act -----------------------------------------------------------
        Socket result = factory.createSocket(remoteAddress, remotePort, localAddress, localPort);

        // ----- assert --------------------------------------------------------
        assertSame("The socket returned by ConfigurableSSLSocketFactory should be the one supplied by the delegate",
                mockSocket, result);
        Mockito.verify(mockDelegate).createSocket(remoteAddress, remotePort, localAddress, localPort);
    }
}
