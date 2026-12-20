package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLConfigurableServerSocket_getDefaultProtocols_1_STest {

    @Test
    public void testGetDefaultProtocols() throws Exception {
        // Bind to an ephemeral port so the test does not interfere with other services.
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(0);
        try {
            String[] expected = new String[] { "TLSv1.2", "TLSv1.3" };
            // Configure the socket with a known set of default protocols.
            socket.setDefaultProtocols(expected);
            // Retrieve the protocols via the method under test.
            String[] actual = socket.getDefaultProtocols();
            // Verify that the returned array matches what we set.
            assertArrayEquals("The default protocols returned should match the ones set", expected, actual);
        } finally {
            // Ensure the socket is closed even if the assertion fails.
            socket.close();
        }
    }
}
