package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

/**
 * Tests the {@link ConfigurableSSLServerSocketFactory#createServerSocket(int, int, InetAddress)}
 * method. The test creates a server socket bound to the loop‑back address on an
 * automatically assigned port (port 0) and verifies that the returned socket
 * is an {@link SSLServerSocket} that is bound and has at least one enabled
 * protocol.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_1_STest {

    @Test
    public void testCreateServerSocket() throws IOException {
        // Arrange: a factory with default configuration and the loop‑back address.
        // The ConfigurableSSLServerSocketFactory constructor requires an
        // SSLParametersConfiguration and an SSLServerSocketFactory.
        SSLParametersConfiguration sslParamsConfig = new SSLParametersConfiguration();
        SSLServerSocketFactory defaultFactory = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(sslParamsConfig, defaultFactory);

        InetAddress loopback = InetAddress.getLoopbackAddress();

        // Act: ask the factory to create a server socket on an automatically chosen port.
        ServerSocket serverSocket = factory.createServerSocket(0, 0, loopback);

        try {
            // Assert: the socket is not null and is bound.
            assertNotNull("Factory returned null", serverSocket);
            assertTrue("Socket should be bound", serverSocket.isBound());

            // Assert: the concrete type is SSLServerSocket.
            assertThat(serverSocket, instanceOf(SSLServerSocket.class));

            SSLServerSocket sslSocket = (SSLServerSocket) serverSocket;

            // Assert: at least one protocol is enabled (e.g., TLSv1.2, TLSv1.3, etc.).
            String[] enabledProtocols = sslSocket.getEnabledProtocols();
            assertNotNull("Enabled protocols array is null", enabledProtocols);
            assertThat("There should be at least one enabled protocol",
                    enabledProtocols.length, greaterThan(0));

            // Optional sanity check: the socket is bound to the expected address.
            assertEquals("Socket should be bound to the loop‑back address",
                    loopback, serverSocket.getInetAddress());
        } finally {
            // Clean‑up: close the socket to free the port.
            serverSocket.close();
        }
    }
}
