package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import javax.net.ssl.SSLServerSocketFactory;
import javax.net.ssl.SSLServerSocket;
import java.io.IOException;

/**
 * Tests the {@link ConfigurableSSLServerSocketFactory#createServerSocket(int, int)} method.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_2_SDTest {

    @Test
    public void testCreateServerSocket() throws IOException {
        // --- Arrange ---------------------------------------------------------
        // Mock the low‑level SSLServerSocket that will be returned by the factory.
        SSLServerSocket mockSocket = mock(SSLServerSocket.class);

        // Mock the SSLServerSocketFactory to return the mock socket.
        SSLServerSocketFactory mockFactory = mock(SSLServerSocketFactory.class);
        when(mockFactory.createServerSocket(eq(1234), eq(50))).thenReturn(mockSocket);

        // Prepare the SSL parameters configuration that the factory will use.
        String[] protocols = new String[] { "TLSv1.2" };
        String[] ciphers   = new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" };

        SSLParametersConfiguration mockConfig = mock(SSLParametersConfiguration.class);
        when(mockConfig.getEnabledProtocols()).thenReturn(protocols);
        when(mockConfig.getEnabledCipherSuites()).thenReturn(ciphers);
        when(mockConfig.isNeedClientAuth()).thenReturn(true);
        when(mockConfig.isWantClientAuth()).thenReturn(false);

        // Create the ConfigurableSSLServerSocketFactory with the mocked configuration
        // and the mocked underlying factory.
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(mockConfig, mockFactory);

        // --- Act -------------------------------------------------------------
        SSLServerSocket result = (SSLServerSocket) factory.createServerSocket(1234, 50);

        // --- Assert ----------------------------------------------------------
        // The socket returned by the factory should be the mock we prepared.
        assertSame("Returned socket should be the mock socket", mockSocket, result);

        // Verify that the underlying factory was invoked with the correct arguments.
        verify(mockFactory, times(1)).createServerSocket(1234, 50);

        // Verify that the socket was configured according to the supplied SSLParametersConfiguration.
        verify(mockSocket, times(1)).setEnabledProtocols(protocols);
        verify(mockSocket, times(1)).setEnabledCipherSuites(ciphers);
        verify(mockSocket, times(1)).setNeedClientAuth(true);
        verify(mockSocket, times(1)).setWantClientAuth(false);
    }
}
