package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import org.mockito.Mockito;

import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.SSLSocket;
import java.net.InetAddress;
import java.net.Socket;

/**
 * Tests for {@link ConfigurableSSLSocketFactory#createSocket(InetAddress, int)}.
 */
public class ConfigurableSSLSocketFactory_createSocket_2_SDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – mock the collaborators required by ConfigurableSSLSocketFactory
        // --------------------------------------------------------------------
        // 1. Mock the low‑level SSL objects
        SSLSocketFactory mockFactory = Mockito.mock(SSLSocketFactory.class);
        SSLSocket mockSocket = Mockito.mock(SSLSocket.class);

        // 2. Mock the configuration holder that supplies protocol / cipher suite info
        SSLParametersConfiguration mockConfig = Mockito.mock(SSLParametersConfiguration.class);

        // 3. Define the behaviour of the mocks
        InetAddress host = InetAddress.getByName("127.0.0.1");
        int port = 8443;

        Mockito.when(mockFactory.createSocket(host, port)).thenReturn(mockSocket);

        String[] enabledProtocols = new String[] { "TLSv1.2" };
        String[] enabledCipherSuites = new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" };

        Mockito.when(mockConfig.getEnabledProtocols()).thenReturn(enabledProtocols);
        Mockito.when(mockConfig.getEnabledCipherSuites()).thenReturn(enabledCipherSuites);

        // --------------------------------------------------------------------
        // Act – create the factory under test and invoke the method
        // --------------------------------------------------------------------
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(mockConfig, mockFactory);
        Socket result = factory.createSocket(host, port);

        // --------------------------------------------------------------------
        // Assert – verify the contract
        // --------------------------------------------------------------------
        // The returned socket must be the mock we prepared
        assertSame("Factory should return the socket produced by the underlying SSLSocketFactory",
                mockSocket, result);

        // Verify that the underlying factory was called with the correct arguments
        Mockito.verify(mockFactory, Mockito.times(1)).createSocket(host, port);

        // Verify that the socket options from the configuration were applied
        Mockito.verify(mockSocket, Mockito.times(1)).setEnabledProtocols(enabledProtocols);
        Mockito.verify(mockSocket, Mockito.times(1)).setEnabledCipherSuites(enabledCipherSuites);
    }
}
