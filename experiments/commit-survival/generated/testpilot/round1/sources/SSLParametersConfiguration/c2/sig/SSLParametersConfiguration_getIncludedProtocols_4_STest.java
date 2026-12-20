package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getIncludedProtocols_4_STest {

    @Test
    public void testGetIncludedProtocols() {
        // Create a fresh configuration – by default no protocols are included.
        SSLParametersConfiguration config = new SSLParametersConfiguration();
        assertNull("When nothing is configured, getIncludedProtocols() should return null",
                config.getIncludedProtocols());

        // Configure a known list of protocols.
        String expected = "TLSv1.2,TLSv1.3";
        config.setIncludedProtocols("TLSv1.2, TLSv1.3"); // note the space after the comma

        // The getter should return the protocols exactly as they were supplied,
        // without the extra whitespace.
        String actual = config.getIncludedProtocols();
        assertNotNull("After setting, getIncludedProtocols() must not return null", actual);
        // Normalise whitespace for a robust comparison.
        String normalised = actual.replaceAll("\\s+", "");
        assertEquals("The included protocols should match the configured value",
                expected, normalised);
    }
}
