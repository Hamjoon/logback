package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.net.ServerSocket;
import javax.net.ssl.SSLServerSocket;

/**
 * Tests for {@link ConfigurableSSLServerSocketFactory#createServerSocket(int)}.
 * The test creates a server socket on an automatically assigned port (port 0)
 * and verifies that the returned socket is a bound {@link SSLServerSocket}
 * with at least one enabled protocol.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_3_STest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // Arrange – use the default constructor (logback supplies a sensible default SSLContext)
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory();

        // Act – ask the factory to create a server socket on an arbitrary free port (0)
        ServerSocket serverSocket = factory.createServerSocket(0);

        // Assert – basic sanity checks
        assertNotNull("Factory should not return null", serverSocket);
        assertTrue("Socket should be bound after creation", serverSocket.isBound());
        assertTrue("Socket should be an SSLServerSocket", serverSocket instanceof SSLServerSocket);

        // Further assert that the SSLServerSocket has at least one enabled protocol
        SSLServerSocket sslSocket = (SSLServerSocket) serverSocket;
        String[] enabledProtocols = sslSocket.getEnabledProtocols();
        assertNotNull("Enabled protocols array must not be null", enabledProtocols);
        assertThat("There should be at least one enabled protocol", enabledProtocols.length,
                Matchers.greaterThan(0));

        // Clean‑up
        serverSocket.close();
    }
}
