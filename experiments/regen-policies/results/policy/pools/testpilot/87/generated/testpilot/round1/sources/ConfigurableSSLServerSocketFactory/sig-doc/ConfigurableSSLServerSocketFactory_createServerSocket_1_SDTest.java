package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

/**
 * Unit test for {@link ConfigurableSSLServerSocketFactory#createServerSocket(int, int, InetAddress)}.
 * The test uses a mocked delegate {@link SSLServerSocketFactory} to verify that the
 * {@link ConfigurableSSLServerSocketFactory} correctly forwards the creation request and
 * applies the configured SSL parameters to the resulting {@link SSLServerSocket}.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_1_SDTest {

    @Test
    public void testCreateServerSocket() throws IOException {
        // ----- arrange -------------------------------------------------------
        int port = 12345;
        int backlog = 50;
        InetAddress address = InetAddress.getByName("127.0.0.1");

        // mock the delegate factory and the socket it will produce
        SSLServerSocketFactory delegateFactory = mock(SSLServerSocketFactory.class);
        SSLServerSocket mockSocket = mock(SSLServerSocket.class);
        when(delegateFactory.createServerSocket(port, backlog, address)).thenReturn(mockSocket);

        // configure the ConfigurableSSLServerSocketFactory with the mock delegate
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory();
        factory.setDelegate(delegateFactory);                     // inject mock delegate
        factory.setEnabledProtocols(new String[] { "TLSv1.2" });
        factory.setEnabledCipherSuites(new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" });
        factory.setNeedClientAuth(true);
        factory.setWantClientAuth(false);

        // ----- act -----------------------------------------------------------
        ServerSocket result = factory.createServerSocket(port, backlog, address);

        // ----- assert --------------------------------------------------------
        // the returned socket must be the mock we supplied
        assertSame("Factory should return the socket produced by the delegate", mockSocket, result);

        // verify that the delegate was called with the exact arguments
        verify(delegateFactory, times(1)).createServerSocket(port, backlog, address);

        // verify that the SSL parameters were applied to the socket
        verify(mockSocket, times(1)).setEnabledProtocols(eq(new String[] { "TLSv1.2" }));
        verify(mockSocket, times(1)).setEnabledCipherSuites(eq(new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" }));
        verify(mockSocket, times(1)).setNeedClientAuth(true);
        verify(mockSocket, times(1)).setWantClientAuth(false);
    }
}
