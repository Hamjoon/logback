package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.assertArrayEquals;

/**
 * Tests for {@link SSLConfigurableSocket#getDefaultProtocols()}.
 */
public class SSLConfigurableSocket_getDefaultProtocols_1_STest {

    @Test
    public void testGetDefaultProtocols() {
        // Create an anonymous concrete instance of the (possibly abstract) SSLConfigurableSocket
        SSLConfigurableSocket socket = new SSLConfigurableSocket() {};

        // Define a known set of default protocols
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };

        // Configure the socket with those default protocols
        socket.setDefaultProtocols(expectedProtocols);

        // Retrieve the default protocols via the method under test
        String[] actualProtocols = socket.getDefaultProtocols();

        // Verify that the returned array matches the one we set
        assertArrayEquals("The default protocols returned by getDefaultProtocols() should match the configured value.",
                expectedProtocols, actualProtocols);
    }
}
