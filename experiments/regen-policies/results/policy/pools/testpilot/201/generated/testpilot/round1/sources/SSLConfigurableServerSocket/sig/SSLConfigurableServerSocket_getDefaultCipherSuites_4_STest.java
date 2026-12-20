package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

/**
 * Tests for {@link SSLConfigurableServerSocket#getDefaultCipherSuites()}.
 */
public class SSLConfigurableServerSocket_getDefaultCipherSuites_4_STest {

    @Test
    public void testGetDefaultCipherSuites() throws Exception {
        // Create a real SSLServerSocket on an ephemeral port.
        SSLServerSocketFactory factory = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();
        SSLServerSocket sslServerSocket = (SSLServerSocket) factory.createServerSocket(0);

        // Wrap it with the Logback configurable socket.
        SSLConfigurableServerSocket configurableSocket = new SSLConfigurableServerSocket(sslServerSocket);

        // Invoke the method under test.
        String[] defaultCipherSuites = configurableSocket.getDefaultCipherSuites();

        // Verify that the result is not null.
        assertNotNull("Default cipher suites should not be null", defaultCipherSuites);

        // Verify that the returned array matches the underlying SSLServerSocket's enabled suites.
        String[] expectedCipherSuites = sslServerSocket.getEnabledCipherSuites();
        assertArrayEquals("Default cipher suites should match the underlying SSLServerSocket's enabled suites",
                expectedCipherSuites, defaultCipherSuites);

        // Clean up.
        sslServerSocket.close();
    }
}
