package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

/**
 * Test for {@link SSLConfigurableServerSocket#getDefaultCipherSuites()}.
 */
public class SSLConfigurableServerSocket_getDefaultCipherSuites_4_STest {

    @Test
    public void testGetDefaultCipherSuites() throws Exception {
        // Obtain a real SSLServerSocket from the default factory.
        SSLServerSocketFactory factory = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();
        SSLServerSocket underlying = (SSLServerSocket) factory.createServerSocket(0); // 0 = any free port

        // Wrap it with the Logback configurable socket.
        SSLConfigurableServerSocket wrapper = new SSLConfigurableServerSocket(underlying);
        try {
            String[] expected = underlying.getSupportedCipherSuites();
            String[] actual = wrapper.getDefaultCipherSuites();

            // The wrapper should delegate to the underlying socket's supported cipher suites.
            assertArrayEquals(
                    "Default cipher suites should match the underlying SSLServerSocket's supported suites",
                    expected, actual);
        } finally {
            // Ensure resources are released even if the assertion fails.
            underlying.close();   // SSLConfigurableServerSocket does not expose a close() method.
        }
    }
}
