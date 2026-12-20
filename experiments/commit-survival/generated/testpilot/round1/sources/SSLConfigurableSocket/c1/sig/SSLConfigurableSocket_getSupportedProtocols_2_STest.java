package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;

/**
 * Tests for {@link SSLConfigurableSocket#getSupportedProtocols()}.
 */
public class SSLConfigurableSocket_getSupportedProtocols_2_STest {

    @Test
    public void testGetSupportedProtocols() throws Exception {
        // Create a real SSLSocket (unconnected) to obtain the platform‑provided protocol list.
        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(null, null, null);
        SSLSocket sslSocket = (SSLSocket) sslContext.getSocketFactory().createSocket();

        // Wrap the SSLSocket with the Logback SSLConfigurableSocket.
        SSLConfigurableSocket configurableSocket = new SSLConfigurableSocket(sslSocket);
        try {
            String[] supported = configurableSocket.getSupportedProtocols();

            // The method must never return null.
            assertNotNull("Supported protocols should not be null", supported);

            // The array should contain at least one entry.
            assertThat("Supported protocols array should not be empty",
                       supported.length, Matchers.greaterThan(0));

            // At least one of the reported protocols should be a TLS protocol.
            boolean hasTls = false;
            for (String protocol : supported) {
                if (protocol != null && protocol.startsWith("TLS")) {
                    hasTls = true;
                    break;
                }
            }
            assertTrue("At least one TLS protocol should be reported", hasTls);
        } finally {
            // Clean up the socket created for the test.
            sslSocket.close();
        }
    }
}
