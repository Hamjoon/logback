package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.util.Arrays;

/**
 * Tests for {@link SSLConfigurableSocket#getDefaultProtocols()}.
 */
public class SSLConfigurableSocket_getDefaultProtocols_1_STest {

    /**
     * A concrete subclass that supplies a real {@link SSLSocket} to the
     * {@link SSLConfigurableSocket} constructor.  This allows us to instantiate
     * {@link SSLConfigurableSocket} without dealing with any protected abstract
     * methods.
     */
    private static class TestableSSLConfigurableSocket extends SSLConfigurableSocket {
        public TestableSSLConfigurableSocket() {
            super(createSslSocket());
        }

        /**
         * Creates an unconnected {@link SSLSocket} using the JVM's default
         * {@link SSLContext}.  The socket is only needed so that the superclass
         * can query its supported protocols.
         */
        private static SSLSocket createSslSocket() {
            try {
                SSLContext ctx = SSLContext.getDefault();
                SSLSocketFactory factory = ctx.getSocketFactory();
                // The no‑arg createSocket() returns an unconnected socket.
                return (SSLSocket) factory.createSocket();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testGetDefaultProtocols() throws Exception {
        // Arrange – create a socket that will use the default SSLContext
        SSLConfigurableSocket socket = new TestableSSLConfigurableSocket();

        // Act – obtain the default protocols reported by the class under test
        String[] defaultProtocols = socket.getDefaultProtocols();

        // Assert – the result must be non‑null and contain at least one protocol
        assertNotNull("Default protocols should not be null", defaultProtocols);
        assertTrue("Default protocols should contain at least one entry",
                defaultProtocols.length > 0);

        // Obtain the reference list of protocols from a real SSLSocket created
        // from the same default SSLContext.
        SSLContext ctx = SSLContext.getDefault();
        SSLSocketFactory factory = ctx.getSocketFactory();
        try (SSLSocket ss = (SSLSocket) factory.createSocket()) {
            String[] supported = ss.getSupportedProtocols();

            // The method under test is expected to return the same set of protocols
            // (order is not guaranteed, so we compare as collections).
            assertThat("Returned protocols should match the socket's supported protocols",
                    Arrays.asList(defaultProtocols),
                    Matchers.containsInAnyOrder(Arrays.asList(supported).toArray()));
        }
    }
}
