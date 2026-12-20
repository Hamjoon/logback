package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.util.Arrays;

/**
 * Test for {@link SSLConfigurableServerSocket#getDefaultProtocols()}.
 *
 * The original test used a try‑with‑resources block with a constructor that does not exist
 * (int port) and also assumed that {@code SSLConfigurableServerSocket} implements {@code AutoCloseable}.
 * In the current Logback implementation the class only has a constructor that accepts an
 * {@link SSLServerSocket} and does not implement {@code AutoCloseable}.  This fixed version
 * creates a real {@code SSLServerSocket} via the default {@code SSLServerSocketFactory},
 * wraps it, and closes the wrapper explicitly.
 */
public class SSLConfigurableServerSocket_getDefaultProtocols_1_STest {

    @Test
    public void testGetDefaultProtocols() throws Exception {
        // Obtain a plain SSLServerSocket bound to an ephemeral port (0)
        SSLServerSocketFactory factory = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();
        SSLServerSocket rawSocket = (SSLServerSocket) factory.createServerSocket(0);

        // Wrap the raw socket with the Logback configurable wrapper
        SSLConfigurableServerSocket serverSocket = new SSLConfigurableServerSocket(rawSocket);
        try {
            String[] defaultProtocols = serverSocket.getDefaultProtocols();

            // The method must never return null.
            assertNotNull("Default protocols array should not be null", defaultProtocols);

            // There should be at least one protocol advertised by the underlying SSL implementation.
            assertTrue("Default protocols array should contain at least one entry",
                    defaultProtocols.length > 0);

            // All modern JDKs expose TLS protocols; verify that at least one starts with "TLS".
            assertThat("At least one default protocol should start with \"TLS\"",
                    Arrays.asList(defaultProtocols),
                    Matchers.hasItem(Matchers.startsWith("TLS")));
        } finally {
            // Ensure resources are released even if the test fails.
            serverSocket.close();
        }
    }
}
