package ch.qos.logback.core.net.ssl;

import org.junit.Test;

import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.net.ServerSocket;

import static org.junit.Assert.*;

public class ConfigurableSSLServerSocketFactory_createServerSocket_3_SDTest {

    @Test
    public void testCreateServerSocket() throws IOException {
        // Arrange: create a factory with default configuration.
        SSLParametersConfiguration sslParams = new SSLParametersConfiguration(); // default (no‑op) config
        SSLServerSocketFactory sslFactory = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(sslParams, sslFactory);

        // Act: ask the factory to create a server socket on an automatically assigned port (0).
        ServerSocket serverSocket = factory.createServerSocket(0);

        // Assert: the socket is non‑null, bound, and has a valid (positive) local port.
        assertNotNull("Factory should return a non‑null ServerSocket", serverSocket);
        assertTrue("ServerSocket should be bound after creation", serverSocket.isBound());
        assertTrue("ServerSocket should have a positive local port", serverSocket.getLocalPort() > 0);

        // Clean up.
        serverSocket.close();
    }
}
