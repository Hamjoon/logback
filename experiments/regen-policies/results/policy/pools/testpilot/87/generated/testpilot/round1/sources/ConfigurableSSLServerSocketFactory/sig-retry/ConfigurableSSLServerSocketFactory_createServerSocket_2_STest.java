package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.net.ServerSocket;

/**
 * Tests {@link ConfigurableSSLServerSocketFactory#createServerSocket(int, int)}.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_2_STest {

    @Test
    public void testCreateServerSocket() throws IOException {
        // -----------------------------------------------------------------
        // test data
        // -----------------------------------------------------------------
        final int port = 0;               // let the system pick a free port
        final int backlog = 5;
        final String[] protocols = new String[]{"TLSv1.2"};
        final String[] cipherSuites = new String[]{"TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"};
        final boolean needClientAuth = true;
        final boolean wantClientAuth = false;

        // -----------------------------------------------------------------
        // mocks
        // -----------------------------------------------------------------
        // mock the socket that will be returned by the underlying factory
        SSLServerSocket mockSocket = Mockito.mock(SSLServerSocket.class);

        // mock the underlying SSLServerSocketFactory
        SSLServerSocketFactory mockFactory = Mockito.mock(SSLServerSocketFactory.class);
        Mockito.when(mockFactory.createServerSocket(port, backlog)).thenReturn(mockSocket);

        // mock the SSLParametersConfiguration that supplies the SSL settings
        SSLParametersConfiguration mockParams = Mockito.mock(SSLParametersConfiguration.class);
        Mockito.when(mockParams.getEnabledProtocols()).thenReturn(protocols);
        Mockito.when(mockParams.getEnabledCipherSuites()).thenReturn(cipherSuites);
        Mockito.when(mockParams.isNeedClientAuth()).thenReturn(needClientAuth);
        Mockito.when(mockParams.isWantClientAuth()).thenReturn(wantClientAuth);

        // -----------------------------------------------------------------
        // object under test
        // -----------------------------------------------------------------
        // the factory is constructed with the mocked configuration and factory
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(mockParams, mockFactory);

        // -----------------------------------------------------------------
        // exercise
        // -----------------------------------------------------------------
        ServerSocket result = factory.createServerSocket(port, backlog);

        // -----------------------------------------------------------------
        // verify
        // -----------------------------------------------------------------
        // the returned socket must be the mock we supplied
        assertSame("Factory should return the socket produced by the underlying SSLServerSocketFactory",
                mockSocket, result);

        // verify that the underlying factory was called with the correct arguments
        Mockito.verify(mockFactory, Mockito.times(1)).createServerSocket(port, backlog);

        // verify that the socket was configured according to the supplied parameters
        Mockito.verify(mockSocket, Mockito.times(1)).setEnabledProtocols(protocols);
        Mockito.verify(mockSocket, Mockito.times(1)).setEnabledCipherSuites(cipherSuites);
        Mockito.verify(mockSocket, Mockito.times(1)).setNeedClientAuth(needClientAuth);
        Mockito.verify(mockSocket, Mockito.times(1)).setWantClientAuth(wantClientAuth);
    }
}
