package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.net.InetAddress;

/**
 * Tests the {@link ConfigurableSSLServerSocketFactory#createServerSocket(int, int, InetAddress)} method.
 * The test uses mocked {@link SSLServerSocketFactory} and {@link SSLParametersConfiguration}
 * to avoid real SSL infrastructure and verifies that the socket returned by the factory
 * is the one supplied by the underlying {@link SSLServerSocketFactory} and that the
 * configuration object is applied to the socket.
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

        // Mock the configuration object that will be used to configure the socket.
        SSLParametersConfiguration mockConfig = Mockito.mock(SSLParametersConfiguration.class);

        // Create the ConfigurableSSLServerSocketFactory instance under test.
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(mockConfig, mockSocketFactory);

        // --- act -------------------------------------------------------------

        InetAddress bindAddr = InetAddress.getByName("127.0.0.1");
        SSLServerSocket resultSocket = (SSLServerSocket) factory.createServerSocket(0, 50, bindAddr);

        // --- assert ----------------------------------------------------------

        // The socket returned must be the mock we prepared.
        assertSame("Factory should return the socket supplied by the SSLServerSocketFactory",
                mockSocket, resultSocket);

        // Verify that the configuration object was asked to configure the socket.
        Mockito.verify(mockConfig).configure(Mockito.same(mockSocket));
    }
}
