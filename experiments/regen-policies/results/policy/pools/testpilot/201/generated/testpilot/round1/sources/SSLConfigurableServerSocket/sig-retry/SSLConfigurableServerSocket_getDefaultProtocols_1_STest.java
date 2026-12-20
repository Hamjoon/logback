package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

/**
 * Test for {@link SSLConfigurableServerSocket#getDefaultProtocols()}.
 *
 * The original test attempted to instantiate {@code SSLConfigurableServerSocket}
 * with an {@code int} port and called methods that do not exist on the class.
 * The real {@code SSLConfigurableServerSocket} wraps an existing
 * {@link SSLServerSocket} and provides {@code setDefaultProtocols},
 * {@code getDefaultProtocols} and other configuration helpers, but it does
 * not expose a {@code close()} method directly.  The underlying
 * {@code SSLServerSocket} must therefore be closed explicitly.
 */
public class SSLConfigurableServerSocket_getDefaultProtocols_1_STest {

    @Test
    public void testGetDefaultProtocols() throws Exception {
        // Create a real SSLServerSocket bound to an ephemeral port.
        SSLServerSocketFactory factory = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();
        SSLServerSocket underlying = (SSLServerSocket) factory.createServerSocket(0);

        // Wrap the SSLServerSocket with the Logback configurable wrapper.
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(underlying);
        try {
            // Define the expected default protocols.
            String[] expected = new String[] { "TLSv1.2", "TLSv1.3" };

            // Configure the wrapper with those protocols.
            socket.setDefaultProtocols(expected);

            // Retrieve the protocols via the method under test.
            String[] actual = socket.getDefaultProtocols();

            // Verify that the returned array matches what we set.
            assertArrayEquals(
                "The default protocols returned should match the ones set",
                expected,
                actual
            );
        } finally {
            // Ensure the underlying socket is closed even if the assertion fails.
            underlying.close();
        }
    }
}
