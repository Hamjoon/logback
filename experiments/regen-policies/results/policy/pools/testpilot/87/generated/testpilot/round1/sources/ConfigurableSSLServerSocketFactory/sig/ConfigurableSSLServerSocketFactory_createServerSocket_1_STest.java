package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import org.junit.Test;

import java.net.InetAddress;
import java.net.ServerSocket;

import static org.junit.Assert.*;

public class ConfigurableSSLServerSocketFactory_createServerSocket_1_STest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // Arrange: create the factory under test
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory();

        // Use the loopback address so the test does not depend on external network configuration
        InetAddress loopback = InetAddress.getByName("127.0.0.1");

        // Act: ask the factory to create a server socket bound to an automatically‑chosen port (0)
        try (ServerSocket serverSocket = factory.createServerSocket(0, 0, loopback)) {

            // Assert: the socket is created, is an SSLServerSocket, and is correctly bound
            assertNotNull("Factory should return a non‑null ServerSocket", serverSocket);
            assertTrue("Returned socket should be an instance of SSLServerSocket",
                    serverSocket instanceof javax.net.ssl.SSLServerSocket);
            assertTrue("Socket should be bound after creation", serverSocket.isBound());

            // The socket should be bound to the loopback address we supplied
            assertEquals("Socket should be bound to the requested InetAddress",
                    loopback, serverSocket.getInetAddress());
        }
        // The try‑with‑resources block ensures the socket is closed after the test
    }
}
