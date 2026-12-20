package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import javax.net.ssl.SSLContext;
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

        // Mock the SSLContext to return the mocked factory.
        SSLContext mockContext = mock(SSLContext.class);
        when(mockContext.getServerSocketFactory()).thenReturn(mockFactory);

        // Create the ConfigurableSSLServerSocketFactory and inject the mocked SSLContext.
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory();
        factory.setSslContext(mockContext);

        // Configure the factory – these values will be applied to the returned socket.
        String[] protocols = new String[] { "TLSv1.2" };
        String[] ciphers   = new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" };
        factory.setEnabledProtocols(protocols);
        factory.setEnabledCipherSuites(ciphers);
        factory.setNeedClientAuth(true);
        factory.setWantClientAuth(false);

        // --- Act -------------------------------------------------------------
        SSLServerSocket result = (SSLServerSocket) factory.createServerSocket(1234, 50);

        // --- Assert ----------------------------------------------------------
        // The socket returned by the factory should be the mock we prepared.
        assertSame("Returned socket should be the mock socket", mockSocket, result);

        // Verify that the underlying factory was invoked with the correct arguments.
        verify(mockFactory, times(1)).createServerSocket(1234, 50);

        // Verify that the socket was configured according to the factory's settings.
        verify(mockSocket, times(1)).setEnabledProtocols(protocols);
        verify(mockSocket, times(1)).setEnabledCipherSuites(ciphers);
        verify(mockSocket, times(1)).setNeedClientAuth(true);
        // setWantClientAuth should be called with false (the default is false, but the
        // implementation explicitly sets it, so we verify the interaction).
        verify(mockSocket, times(1)).setWantClientAuth(false);
    }
}
