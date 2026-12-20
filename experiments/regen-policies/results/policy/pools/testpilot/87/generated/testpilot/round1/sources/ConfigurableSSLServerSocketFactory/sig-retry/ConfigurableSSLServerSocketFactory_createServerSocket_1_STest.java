package ch.qos.logback.core.net.ssl;

import org.junit.Test;

import javax.net.ssl.SSLServerSocketFactory;
import java.net.InetAddress;
import java.net.ServerSocket;

import static org.junit.Assert.*;

public class ConfigurableSSLServerSocketFactory_createServerSocket_1_STest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // Arrange: create the factory under test.
        // The ConfigurableSSLServerSocketFactory constructor requires an SSLParametersConfiguration
        // and an SSLServerSocketFactory. We use the default implementations provided by Logback
        // and the JDK respectively.
        SSLParametersConfiguration sslParamsConfig = new SSLParametersConfiguration();
        SSLServerSocketFactory defaultFactory = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(sslParamsConfig, defaultFactory);

        // Use the loopback address so the test does not depend on external network configuration.
        InetAddress loopback = InetAddress.getByName("127.0.0.1");

        // Act: ask the factory to create a server socket bound to an automatically‑chosen port (0).
        try (ServerSocket serverSocket = factory.createServerSocket(0, 0, loopback)) {

            // Assert: the socket is created, is an SSLServerSocket, and is correctly bound.
            assertNotNull("Factory should return a non‑null ServerSocket", serverSocket);
            assertTrue("Returned socket should be an instance of SSLServerSocket",
                    serverSocket instanceof javax.net.ssl.SSLServerSocket);
            assertTrue("Socket should be bound after creation", serverSocket.isBound());

            // The socket should be bound to the loopback address we supplied.
            assertEquals("Socket should be bound to the requested InetAddress",
                    loopback, serverSocket.getInetAddress());
        }
        // The try‑with‑resources block ensures the socket is closed after the test.
    }
}
