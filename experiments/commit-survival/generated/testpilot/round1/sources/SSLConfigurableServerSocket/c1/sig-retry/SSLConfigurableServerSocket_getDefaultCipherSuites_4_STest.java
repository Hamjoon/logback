package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.IOException;
import java.util.Arrays;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

public class SSLConfigurableServerSocket_getDefaultCipherSuites_4_STest {

    @Test
    public void testGetDefaultCipherSuites() throws IOException {
        SSLConfigurableServerSocket serverSocket = null;
        SSLServerSocket underlying = null;
        try {
            // Create a plain SSLServerSocket bound to an ephemeral port (0)
            SSLServerSocketFactory factory = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();
            underlying = (SSLServerSocket) factory.createServerSocket(0);

            // Wrap the plain SSLServerSocket with the configurable wrapper
            serverSocket = new SSLConfigurableServerSocket(underlying);

            String[] defaultCiphers = serverSocket.getDefaultCipherSuites();

            // The method must never return null.
            assertNotNull("Default cipher suites should not be null", defaultCiphers);
            // There should be at least one default cipher suite.
            assertTrue("Default cipher suites should contain at least one suite", defaultCiphers.length > 0);

            // Verify that every default cipher suite is also reported as supported.
            String[] supportedCiphers = serverSocket.getSupportedCipherSuites();
            assertNotNull("Supported cipher suites should not be null", supportedCiphers);
            assertThat(
                "All default cipher suites must be among the supported suites",
                Arrays.asList(defaultCiphers),
                Matchers.everyItem(Matchers.isIn(Arrays.asList(supportedCiphers)))
            );
        } finally {
            // Close the underlying socket; SSLConfigurableServerSocket does not expose a close() method.
            if (underlying != null) {
                try {
                    underlying.close();
                } catch (IOException ignored) {
                    // ignore cleanup exception
                }
            }
        }
    }
}
