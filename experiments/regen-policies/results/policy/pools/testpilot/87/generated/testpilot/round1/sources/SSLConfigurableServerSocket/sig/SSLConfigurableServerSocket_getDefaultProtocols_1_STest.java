package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;

public class SSLConfigurableServerSocket_getDefaultProtocols_1_STest {

    @Test
    public void testGetDefaultProtocols() throws Exception {
        // Create a server socket on an ephemeral port (0) so that the test does not
        // depend on any specific network configuration.
        try (SSLConfigurableServerSocket serverSocket = new SSLConfigurableServerSocket(0)) {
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
        }
    }
}
