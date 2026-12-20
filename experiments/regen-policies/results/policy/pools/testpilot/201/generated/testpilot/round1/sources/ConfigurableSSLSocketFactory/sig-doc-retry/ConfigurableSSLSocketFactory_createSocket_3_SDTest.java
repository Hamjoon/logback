package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.SSLSocket;
import java.net.InetAddress;
import java.net.Socket;

/**
 * Tests {@link ConfigurableSSLSocketFactory#createSocket(String, int, InetAddress, int)}.
 */
public class ConfigurableSSLSocketFactory_createSocket_3_SDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // ----- arrange -------------------------------------------------------
        // test data
        final String host = "example.com";
        final int port = 443;
        final InetAddress localHost = InetAddress.getByName("127.0.0.1");
        final int localPort = 12345;
        final String[] protocols = new String[] {"TLSv1.2"};
        final String[] ciphers = new String[] {"TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"};

        // mock the socket that will be returned by the underlying SSLSocketFactory
        SSLSocket mockSocket = mock(SSLSocket.class);
        // make the mock behave like a real socket for the methods we care about
        when(mockSocket.getEnabledProtocols()).thenReturn(new String[0]);
        when(mockSocket.getEnabledCipherSuites()).thenReturn(new String[0]);

        // mock the underlying SSLSocketFactory
        SSLSocketFactory mockFactory = mock(SSLSocketFactory.class);
        when(mockFactory.createSocket(host, port, localHost, localPort)).thenReturn(mockSocket);

        // mock the SSLParametersConfiguration that supplies protocols and cipher suites
        SSLParametersConfiguration mockConfig = mock(SSLParametersConfiguration.class);
        when(mockConfig.getEnabledProtocols()).thenReturn(protocols);
        when(mockConfig.getEnabledCipherSuites()).thenReturn(ciphers);

        // create the ConfigurableSSLSocketFactory under test using the constructor that
        // accepts the configuration and the underlying factory
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(mockConfig, mockFactory);

        // ----- act -----------------------------------------------------------
        Socket result = factory.createSocket(host, port, localHost, localPort);

        // ----- assert --------------------------------------------------------
        // the socket returned must be the mock we prepared
        assertSame("Factory should return the socket produced by the underlying SSLSocketFactory",
                mockSocket, result);

        // verify that the underlying factory was called with the exact arguments
        verify(mockFactory, times(1)).createSocket(host, port, localHost, localPort);

        // verify that the socket was configured with the supplied protocols and ciphers
        verify(mockSocket, times(1)).setEnabledProtocols(protocols);
        verify(mockSocket, times(1)).setEnabledCipherSuites(ciphers);
    }
}
