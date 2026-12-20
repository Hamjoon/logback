package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.net.ServerSocket;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

/**
 * Tests for {@link ConfigurableSSLServerSocketFactory#createServerSocket(int, int)}.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_2_SDTest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // Arrange: create a factory with a default SSLParametersConfiguration and the
        // default SSLServerSocketFactory provided by the JDK.
        SSLParametersConfiguration sslParams = new SSLParametersConfiguration(); // uses default ctor
        SSLServerSocketFactory defaultFactory = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(sslParams, defaultFactory);

        // Act: ask the factory to create a server socket on an automatically assigned port (0)
        // and with a backlog of 0 (default backlog).
        ServerSocket serverSocket = factory.createServerSocket(0, 0);

        // Assert: the returned socket must be non‑null, bound, and an SSLServerSocket.
        assertNotNull("Factory should return a non‑null ServerSocket", serverSocket);
        assertTrue("ServerSocket should be bound after creation", serverSocket.isBound());
        assertTrue("ServerSocket should be an instance of SSLServerSocket",
                serverSocket instanceof SSLServerSocket);

        // Clean up: close the socket to free the port.
        serverSocket.close();
    }
}
