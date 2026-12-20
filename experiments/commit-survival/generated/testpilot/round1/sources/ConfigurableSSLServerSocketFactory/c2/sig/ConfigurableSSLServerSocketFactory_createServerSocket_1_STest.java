package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetAddress;

/**
 * Tests the {@link ConfigurableSSLServerSocketFactory#createServerSocket(int, int, InetAddress)} method.
 * The test uses a mocked {@link SSLContext} / {@link SSLServerSocketFactory} to avoid real SSL
 * infrastructure and verifies that the socket returned by the factory is configured according to
 * the properties set on the {@link ConfigurableSSLServerSocketFactory}.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_1_STest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // --- arrange ---------------------------------------------------------

        // Mock the low‑level SSLServerSocket that will be returned by the factory.
        SSLServerSocket mockSocket = Mockito.mock(SSLServerSocket.class);

        // Mock the SSLServerSocketFactory to return the mocked socket.
        SSLServerSocketFactory mockSocketFactory = Mockito.mock(SSLServerSocketFactory.class);
        Mockito.when(mockSocketFactory.createServerSocket(
                Mockito.anyInt(), Mockito.anyInt(), Mockito.any(InetAddress.class)))
                .thenReturn(mockSocket);

        // Mock the SSLContext to return the mocked socket factory.
        SSLContext mockSslContext = Mockito.mock(SSLContext.class);
        Mockito.when(mockSslContext.getServerSocketFactory()).thenReturn(mockSocketFactory);

        // Create the ConfigurableSSLServerSocketFactory instance under test.
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory();

        // Inject the mocked SSLContext via reflection (the field is private).
        Field ctxField = ConfigurableSSLServerSocketFactory.class.getDeclaredField("sslContext");
        ctxField.setAccessible(true);
        ctxField.set(factory, mockSslContext);

        // Configure the factory – these values will be applied to the socket.
        String[] protocols = new String[] { "TLSv1.2" };
        String[] ciphers   = new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" };
        factory.setEnabledProtocols(protocols);
        factory.setEnabledCipherSuites(ciphers);
        factory.setNeedClientAuth(true);
        factory.setWantClientAuth(false);

        // --- act -------------------------------------------------------------

        InetAddress bindAddr = InetAddress.getByName("127.0.0.1");
        SSLServerSocket resultSocket = (SSLServerSocket) factory.createServerSocket(0, 50, bindAddr);

        // --- assert ----------------------------------------------------------

        // The socket returned must be the mock we prepared.
        assertSame("Factory should return the socket supplied by the SSLContext",
                mockSocket, resultSocket);

        // Verify that the socket was configured with the values we set on the factory.
        Mockito.verify(mockSocket).setEnabledProtocols(Mockito.eq(protocols));
        Mockito.verify(mockSocket).setEnabledCipherSuites(Mockito.eq(ciphers));
        Mockito.verify(mockSocket).setNeedClientAuth(true);
        Mockito.verify(mockSocket).setWantClientAuth(false);
    }
}
