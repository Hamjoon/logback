package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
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
        // --- test data -------------------------------------------------------
        final int port = 0;               // let the system pick a free port
        final int backlog = 5;
        final String[] protocols = new String[]{"TLSv1.2"};
        final String[] cipherSuites = new String[]{"TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"};
        final boolean needClientAuth = true;
        final boolean wantClientAuth = false;

        // --- mocks -----------------------------------------------------------
        SSLServerSocket mockSocket = Mockito.mock(SSLServerSocket.class);
        SSLServerSocketFactory mockFactory = Mockito.mock(SSLServerSocketFactory.class);
        SSLContext mockContext = Mockito.mock(SSLContext.class);

        // when the factory is asked to create a socket, return the mock socket
        Mockito.when(mockFactory.createServerSocket(port, backlog)).thenReturn(mockSocket);
        // when the SSLContext is asked for its ServerSocketFactory, return the mock factory
        Mockito.when(mockContext.getServerSocketFactory()).thenReturn(mockFactory);

        // --- object under test -----------------------------------------------
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory();

        // inject the mocked SSLContext (the class provides a public setter)
        factory.setSslContext(mockContext);
        // configure the factory
        factory.setEnabledProtocols(protocols);
        factory.setEnabledCipherSuites(cipherSuites);
        factory.setNeedClientAuth(needClientAuth);
        factory.setWantClientAuth(wantClientAuth);

        // --- exercise --------------------------------------------------------
        ServerSocket result = factory.createServerSocket(port, backlog);

        // --- verify ----------------------------------------------------------
        // the returned socket must be the mock we supplied
        assertSame("Factory should return the socket produced by the underlying SSLServerSocketFactory",
                mockSocket, result);

        // verify that the underlying factory was called with the correct arguments
        Mockito.verify(mockFactory, Mockito.times(1)).createServerSocket(port, backlog);

        // verify that the socket was configured according to the factory's settings
        Mockito.verify(mockSocket, Mockito.times(1)).setEnabledProtocols(protocols);
        Mockito.verify(mockSocket, Mockito.times(1)).setEnabledCipherSuites(cipherSuites);
        Mockito.verify(mockSocket, Mockito.times(1)).setNeedClientAuth(needClientAuth);
        Mockito.verify(mockSocket, Mockito.times(1)).setWantClientAuth(wantClientAuth);
    }
}
