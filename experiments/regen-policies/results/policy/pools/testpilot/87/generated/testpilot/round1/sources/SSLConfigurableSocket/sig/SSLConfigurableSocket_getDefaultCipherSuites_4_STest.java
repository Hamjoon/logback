package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.ssl.SSLSocketFactory;

/**
 * Test for {@link SSLConfigurableSocket#getDefaultCipherSuites()}.
 */
public class SSLConfigurableSocket_getDefaultCipherSuites_4_STest {

    @Test
    public void testGetDefaultCipherSuites() {
        // Arrange: create an instance of the class under test.
        SSLConfigurableSocket socket = new SSLConfigurableSocket();

        // Act: retrieve the default cipher suites.
        String[] actualCipherSuites = socket.getDefaultCipherSuites();

        // Assert: the result must be non‑null and contain at least one suite.
        assertNotNull("The returned cipher suite array must not be null", actualCipherSuites);
        assertTrue("The returned cipher suite array must contain at least one element",
                actualCipherSuites.length > 0);

        // The expected default suites are those provided by the default SSLSocketFactory.
        String[] expectedCipherSuites = SSLSocketFactory.getDefault().getDefaultCipherSuites();

        // Verify that the implementation returns exactly the same array.
        assertArrayEquals("The default cipher suites should match the SSLSocketFactory defaults",
                expectedCipherSuites, actualCipherSuites);
    }
}
