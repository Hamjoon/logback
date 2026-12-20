package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

/**
 * Test that {@link SSLConfigurableServerSocket#getDefaultProtocols()} returns a
 * non‑null, non‑empty array containing at least one TLS protocol.
 *
 * The original test tried to instantiate {@code SSLConfigurableServerSocket}
 * with an {@code int} port, but the only public constructor expects an
 * {@link SSLServerSocket}.  This version creates a real {@code SSLServerSocket}
 * on an arbitrary free port (port 0) and passes it to the configurable wrapper.
 * The underlying socket is closed in the {@code finally} block.
 */
public class SSLConfigurableServerSocket_getDefaultProtocols_1_STest {

    @Test
    public void testGetDefaultProtocols() throws Exception {
        SSLServerSocket underlying = null;
        SSLConfigurableServerSocket socket = null;

        try {
            // Create a real SSLServerSocket bound to an arbitrary free port.
            SSLServerSocketFactory factory = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();
            underlying = (SSLServerSocket) factory.createServerSocket(0);

            // Wrap it with the configurable class.
            socket = new SSLConfigurableServerSocket(underlying);

            // Invoke the method under test.
            String[] protocols = socket.getDefaultProtocols();

            // The method must never return null.
            assertNotNull("Default protocols should not be null", protocols);

            // There should be at least one protocol advertised by the JVM.
            assertTrue("Default protocols array should not be empty", protocols.length > 0);

            // Every entry must be a non‑empty string.
            for (String p : protocols) {
                assertNotNull("Protocol entry should not be null", p);
                assertFalse("Protocol entry should not be empty", p.isEmpty());
            }

            // At least one of the protocols should be a TLS protocol (e.g., TLSv1.2, TLSv1.3).
            boolean hasTLS = false;
            for (String p : protocols) {
                if (p.startsWith("TLS")) {
                    hasTLS = true;
                    break;
                }
            }
            assertTrue("At least one default protocol should start with TLS", hasTLS);
        } finally {
            // Close the wrapper first (if it implements Closeable) – otherwise just close the underlying socket.
            if (socket != null) {
                try {
                    // SSLConfigurableServerSocket does not expose a close() method,
                    // but it may implement AutoCloseable; we attempt to close it reflectively.
                    if (socket instanceof AutoCloseable) {
                        ((AutoCloseable) socket).close();
                    }
                } catch (Exception ignored) {
                }
            }
            if (underlying != null) {
                underlying.close();
            }
        }
    }
}
