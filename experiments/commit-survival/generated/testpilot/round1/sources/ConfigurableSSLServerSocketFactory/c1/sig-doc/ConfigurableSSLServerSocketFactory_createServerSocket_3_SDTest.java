package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.SSLServerSocket;
import java.io.IOException;

/**
 * Tests for {@link ConfigurableSSLServerSocketFactory#createServerSocket(int)}.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_3_SDTest {

    @Test
    public void testCreateServerSocket() throws IOException {
        // Arrange: create a factory and configure it to require client authentication.
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory();
        factory.setNeedClientAuth(true);   // the property we want to verify on the socket

        // Act: ask the factory to create a server socket on an ephemeral port (0).
        // Using port 0 lets the OS pick a free port, avoiding binding conflicts.
        java.net.ServerSocket serverSocket = factory.createServerSocket(0);

        // Assert: the returned socket must be non‑null and an SSLServerSocket.
        assertNotNull("Factory returned null", serverSocket);
        assertTrue("Returned socket is not an SSLServerSocket",
                serverSocket instanceof SSLServerSocket);

        // Cast to SSLServerSocket to inspect SSL‑specific configuration.
        SSLServerSocket sslSocket = (SSLServerSocket) serverSocket;

        // Verify that the need‑client‑auth flag has been propagated.
        assertTrue("SSLServerSocket should have needClientAuth set to true",
                sslSocket.getNeedClientAuth());

        // Clean up – close the socket to free the port.
        sslSocket.close();
    }
}
