package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.net.InetAddress;
import java.net.Socket;

import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.SSLSocket;

/**
 * Tests {@link ConfigurableSSLSocketFactory#createSocket(String, int, InetAddress, int)}.
 */
public class ConfigurableSSLSocketFactory_createSocket_3_SDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // ----- arrange -------------------------------------------------------
        String host = "example.com";
        int port = 443;
        InetAddress localHost = InetAddress.getByName("127.0.0.1");
        int localPort = 12345;

        // mock the socket that the underlying SSLSocketFactory will return
        SSLSocket mockSocket = Mockito.mock(SSLSocket.class);

        // mock the SSLSocketFactory and program its createSocket method
        SSLSocketFactory mockFactory = Mockito.mock(SSLSocketFactory.class);
        Mockito.when(mockFactory.createSocket(host, port, localHost, localPort))
               .thenReturn(mockSocket);

        // mock the SSLParametersConfiguration (its behaviour is not needed for this test)
        SSLParametersConfiguration mockParamsConfig = Mockito.mock(SSLParametersConfiguration.class);

        // create the factory under test, injecting the mocked configuration and factory
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(mockParamsConfig, mockFactory);

        // ----- act -----------------------------------------------------------
        Socket result = factory.createSocket(host, port, localHost, localPort);

        // ----- assert --------------------------------------------------------
        assertSame("The socket returned should be the one supplied by the mocked SSLSocketFactory",
                   mockSocket, result);

        // verify that the underlying factory was called exactly once with the given arguments
        Mockito.verify(mockFactory).createSocket(host, port, localHost, localPort);
        Mockito.verifyNoMoreInteractions(mockFactory, mockParamsConfig);
    }
}
