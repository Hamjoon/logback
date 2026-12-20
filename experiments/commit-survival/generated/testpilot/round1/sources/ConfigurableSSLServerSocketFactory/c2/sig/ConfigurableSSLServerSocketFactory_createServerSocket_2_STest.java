package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.net.ServerSocket;
import java.util.Arrays;

/**
 * Tests for {@link ConfigurableSSLServerSocketFactory#createServerSocket(int, int)}.
 * The test creates a socket on an OS‑assigned port (port 0) and verifies that
 * the returned socket is an {@link SSLServerSocket} whose configuration reflects
 * the settings applied to the factory.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_2_STest {

    @Test
    public void testCreateServerSocket() throws IOException {
        // --------------------------------------------------------------------
        // Arrange – build a factory and configure it with values that are
        // guaranteed to be supported on any JVM (the first supported protocol
        // and cipher suite are used).
        // --------------------------------------------------------------------
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory();

        // Obtain a baseline SSLServerSocketFactory to discover supported values.
        SSLServerSocketFactory baseline = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();

        // Choose a supported protocol (the first one returned by the JDK).
        String[] supportedProtocols = baseline.getSupportedProtocols();
        assertTrue("JVM must support at least one SSL/TLS protocol", supportedProtocols.length > 0);
        String protocolToUse = supportedProtocols[0];
        factory.setEnabledProtocols(new String[]{protocolToUse});

        // Choose a supported cipher suite (the first one returned by the JDK).
        String[] supportedCiphers = baseline.getSupportedCipherSuites();
        assertTrue("JVM must support at least one cipher suite", supportedCiphers.length > 0);
        String cipherToUse = supportedCiphers[0];
        factory.setEnabledCipherSuites(new String[]{cipherToUse});

        // Client‑auth settings – we deliberately set a mixed configuration.
        factory.setNeedClientAuth(false);
        factory.setWantClientAuth(true);

        // --------------------------------------------------------------------
        // Act – create a server socket on an OS‑assigned port (port = 0) with
        // a backlog of 0 (the default backlog is used by the underlying factory).
        // --------------------------------------------------------------------
        ServerSocket serverSocket = factory.createServerSocket(0, 0);

        // --------------------------------------------------------------------
        // Assert – the socket must be non‑null, be an SSLServerSocket and expose
        // the configuration we supplied.
        // --------------------------------------------------------------------
        assertNotNull("Factory should return a non‑null ServerSocket", serverSocket);
        assertTrue("Returned socket must be an SSLServerSocket",
                serverSocket instanceof SSLServerSocket);

        SSLServerSocket sslSocket = (SSLServerSocket) serverSocket;

        // Verify that the enabled protocol matches what we set.
        assertArrayEquals("Enabled protocols should match the factory configuration",
                new String[]{protocolToUse}, sslSocket.getEnabledProtocols());

        // Verify that the enabled cipher suite matches what we set.
        assertArrayEquals("Enabled cipher suites should match the factory configuration",
                new String[]{cipherToUse}, sslSocket.getEnabledCipherSuites());

        // Verify client‑auth flags.
        assertFalse("needClientAuth should be false as configured", sslSocket.getNeedClientAuth());
        assertTrue("wantClientAuth should be true as configured", sslSocket.getWantClientAuth());

        // The socket should be bound (port != 0 after binding).
        assertTrue("Socket should be bound to a port", sslSocket.getLocalPort() > 0);

        // Clean up.
        sslSocket.close();
    }
}
