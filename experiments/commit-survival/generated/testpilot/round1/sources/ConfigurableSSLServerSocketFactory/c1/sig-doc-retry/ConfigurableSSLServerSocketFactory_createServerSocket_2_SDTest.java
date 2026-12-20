package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLServerSocketFactory;
import javax.net.ssl.SSLServerSocket;
import java.io.IOException;

/**
 * Unit test for {@link ConfigurableSSLServerSocketFactory#createServerSocket(int, int)}.
 * The test verifies that the underlying {@link SSLServerSocketFactory} is delegated to
 * and that the resulting {@link SSLServerSocket} is configured with the
 * protocols, cipher suites and client‑auth settings supplied to the factory.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_2_SDTest {

    @Test
    public void testCreateServerSocket() throws IOException {
        // ----- arrange -------------------------------------------------------
        final int port = 12345;
        final int backlog = 50;

        // mock the low‑level SSLServerSocket that will be returned by the SSLServerSocketFactory
        SSLServerSocket mockSslSocket = Mockito.mock(SSLServerSocket.class);

        // mock the SSLServerSocketFactory that the ConfigurableSSLServerSocketFactory will use
        SSLServerSocketFactory mockFactory = Mockito.mock(SSLServerSocketFactory.class);
        Mockito.when(mockFactory.createServerSocket(port, backlog)).thenReturn(mockSslSocket);

        // configure the SSL parameters that the factory should apply to the socket
        SSLParametersConfiguration parameters = new SSLParametersConfiguration();
        String[] enabledProtocols = new String[] { "TLSv1.2", "TLSv1.3" };
        String[] enabledCipherSuites = new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384" };
        boolean needClientAuth = true;
        boolean wantClientAuth = false;

        parameters.setEnabledProtocols(enabledProtocols);
        parameters.setEnabledCipherSuites(enabledCipherSuites);
        parameters.setNeedClientAuth(needClientAuth);
        parameters.setWantClientAuth(wantClientAuth);

        // create the ConfigurableSSLServerSocketFactory under test
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(parameters, mockFactory);

        // ----- act -----------------------------------------------------------
        SSLServerSocket resultSocket = (SSLServerSocket) factory.createServerSocket(port, backlog);

        // ----- assert ---------------------------------------------------------
        // the socket returned must be the mock we prepared
        assertSame("Factory should return the socket produced by the underlying SSLServerSocketFactory",
                mockSslSocket, resultSocket);

        // verify that the socket was configured with the expected values
        Mockito.verify(mockSslSocket).setEnabledProtocols(Mockito.eq(enabledProtocols));
        Mockito.verify(mockSslSocket).setEnabledCipherSuites(Mockito.eq(enabledCipherSuites));
        Mockito.verify(mockSslSocket).setNeedClientAuth(Mockito.eq(needClientAuth));
        Mockito.verify(mockSslSocket).setWantClientAuth(Mockito.eq(wantClientAuth));

        // also verify that the underlying factory was invoked exactly once with the given arguments
        Mockito.verify(mockFactory, Mockito.times(1)).createServerSocket(port, backlog);
    }
}
