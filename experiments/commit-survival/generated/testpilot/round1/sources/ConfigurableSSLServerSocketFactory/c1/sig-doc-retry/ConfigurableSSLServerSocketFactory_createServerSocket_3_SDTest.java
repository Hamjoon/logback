package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLServerSocket;
import java.io.IOException;

/**
 * Tests for {@link ConfigurableSSLServerSocketFactory#createServerSocket(int)}.
 *
 * The original test failed because {@link ConfigurableSSLServerSocketFactory}
 * does not have a no‑arg constructor and the client‑auth flag must be set via
 * {@link SSLParametersConfiguration}, not directly on the factory.
 *
 * This fixed version creates a proper {@code SSLParametersConfiguration},
 * enables {@code needClientAuth}, supplies a real {@code SSLServerSocketFactory}
 * from the default {@code SSLContext}, and then verifies that the created
 * {@code SSLServerSocket} reflects the requested configuration.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_3_SDTest {

    @Test
    public void testCreateServerSocket() throws IOException {
        // -----------------------------------------------------------------
        // Arrange: build the configuration that the factory will use.
        // -----------------------------------------------------------------
        SSLParametersConfiguration sslParams = new SSLParametersConfiguration();
        sslParams.setNeedClientAuth(true);               // we want client auth required

        // Obtain a real SSLServerSocketFactory from the default SSLContext.
        SSLServerSocketFactory underlyingFactory =
                (SSLServerSocketFactory) SSLContext.getDefault().getServerSocketFactory();

        // Create the configurable factory with the configuration and the underlying factory.
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(sslParams, underlyingFactory);

        // -----------------------------------------------------------------
        // Act: ask the factory to create a server socket on an ephemeral port.
        // -----------------------------------------------------------------
        java.net.ServerSocket serverSocket = factory.createServerSocket(0);

        // -----------------------------------------------------------------
        // Assert: the socket is non‑null, is an SSLServerSocket and respects the
        //         need‑client‑auth setting.
        // -----------------------------------------------------------------
        assertNotNull("Factory returned null", serverSocket);
        assertTrue("Returned socket is not an SSLServerSocket",
                serverSocket instanceof SSLServerSocket);

        SSLServerSocket sslSocket = (SSLServerSocket) serverSocket;
        assertTrue("SSLServerSocket should have needClientAuth set to true",
                sslSocket.getNeedClientAuth());

        // Clean up – close the socket to free the port.
        sslSocket.close();
    }
}
