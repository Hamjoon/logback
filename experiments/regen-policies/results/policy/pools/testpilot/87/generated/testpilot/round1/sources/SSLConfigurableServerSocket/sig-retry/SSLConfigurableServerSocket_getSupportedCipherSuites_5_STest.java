package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

/**
 * Tests for {@link SSLConfigurableServerSocket#getSupportedCipherSuites()}.
 */
public class SSLConfigurableServerSocket_getSupportedCipherSuites_5_STest {

    @Test
    public void testGetSupportedCipherSuites() throws Exception {
        // Create a real SSLServerSocket bound to an ephemeral port.
        SSLServerSocketFactory factory = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();
        SSLServerSocket underlying = (SSLServerSocket) factory.createServerSocket(0);

        // Wrap it with the Logback configurable socket.
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(underlying);
        try {
            // Invoke the method under test.
            String[] supported = socket.getSupportedCipherSuites();

            // Basic sanity checks.
            assertNotNull("Supported cipher suites must not be null", supported);
            assertThat("There should be at least one supported cipher suite",
                    supported.length, Matchers.greaterThan(0));

            // The result must be exactly the same as the underlying SSLServerSocket.
            assertArrayEquals("The returned array should match the underlying socket's array",
                    underlying.getSupportedCipherSuites(), supported);
        } finally {
            // Clean up resources. SSLConfigurableServerSocket does not implement Closeable,
            // so we only need to close the underlying socket.
            underlying.close();
        }
    }
}
