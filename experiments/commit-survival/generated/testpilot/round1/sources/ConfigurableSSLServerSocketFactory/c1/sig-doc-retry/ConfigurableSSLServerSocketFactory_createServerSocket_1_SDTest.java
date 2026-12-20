package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.net.InetAddress;
import java.net.ServerSocket;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

/**
 * Tests for {@link ConfigurableSSLServerSocketFactory#createServerSocket(int, int, InetAddress)}.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_1_SDTest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // Arrange: create a factory with default configuration
        SSLParametersConfiguration sslParams = new SSLParametersConfiguration(); // default config
        SSLServerSocketFactory defaultFactory = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(sslParams, defaultFactory);

        // Use the loopback address and an OS‑assigned (ephemeral) port
        InetAddress loopback = InetAddress.getByName("127.0.0.1");

        ServerSocket serverSocket = null;
        try {
            // Act: ask the factory to create a server socket
            serverSocket = factory.createServerSocket(0, 0, loopback);

            // Assert: the socket is non‑null and bound
            assertNotNull("Factory should return a non‑null ServerSocket", serverSocket);
            assertTrue("ServerSocket should be bound", serverSocket.isBound());

            // The socket should be bound to the requested address
            assertEquals("InetAddress of the socket should match the requested address",
                    loopback, serverSocket.getInetAddress());

            // The OS should have assigned a valid (positive) port number
            int localPort = serverSocket.getLocalPort();
            assertTrue("Local port should be a positive number", localPort > 0);

            // If the implementation returns an SSLServerSocket, verify SSL‑specific defaults
            if (serverSocket instanceof SSLServerSocket) {
                SSLServerSocket sslSocket = (SSLServerSocket) serverSocket;
                assertNotNull("Enabled protocols should not be null", sslSocket.getEnabledProtocols());
                assertNotNull("Enabled cipher suites should not be null", sslSocket.getEnabledCipherSuites());
            }
        } finally {
            // Clean up the socket to avoid resource leaks
            if (serverSocket != null) {
                serverSocket.close();
            }
        }
    }
}
