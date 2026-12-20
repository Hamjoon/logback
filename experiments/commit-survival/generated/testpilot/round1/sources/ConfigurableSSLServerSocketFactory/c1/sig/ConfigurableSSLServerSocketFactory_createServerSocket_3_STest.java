package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import org.junit.Test;

import javax.net.ssl.SSLServerSocket;
import java.io.IOException;
import java.net.ServerSocket;

import static org.junit.Assert.*;

public class ConfigurableSSLServerSocketFactory_createServerSocket_3_STest {

    @Test
    public void testCreateServerSocket() throws IOException {
        // Arrange: create the factory (uses default SSLContext)
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory();

        // Act: ask the factory to create a server socket on an automatically assigned port (0)
        ServerSocket serverSocket = factory.createServerSocket(0);

        // Assert: the returned socket must be non‑null, be an SSLServerSocket and be bound to a real port
        assertNotNull("Factory returned null", serverSocket);
        assertTrue("Returned socket should be an instance of SSLServerSocket",
                serverSocket instanceof SSLServerSocket);
        int assignedPort = serverSocket.getLocalPort();
        assertTrue("Socket should be bound to a positive port number", assignedPort > 0);

        // Clean‑up: close the socket to free the port
        serverSocket.close();
    }
}
