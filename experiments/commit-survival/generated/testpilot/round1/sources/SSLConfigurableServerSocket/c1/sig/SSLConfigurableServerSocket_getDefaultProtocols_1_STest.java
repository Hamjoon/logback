package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SSLConfigurableServerSocket_getDefaultProtocols_1_STest {

    @Test
    public void testGetDefaultProtocols() throws Exception {
        SSLConfigurableServerSocket socket = null;
        try {
            // Bind to an arbitrary free port (0) – the socket will be closed in the finally block.
            socket = new SSLConfigurableServerSocket(0);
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
            if (socket != null) {
                socket.close();
            }
        }
    }
}
