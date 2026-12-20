package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getExcludedProtocols_6_STest {

    @Test
    public void testGetExcludedProtocols() {
        // Create a fresh configuration instance.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default no protocols are excluded.
        assertNull("Excluded protocols should be null when not configured", config.getExcludedProtocols());

        // Configure a comma‑separated list of protocols to be excluded.
        config.setExcludedProtocols("TLSv1,TLSv1.1");

        // Retrieve the excluded protocols and verify they match the expected values.
        String excluded = config.getExcludedProtocols();
        assertNotNull("Excluded protocols should not be null after configuration", excluded);

        // The API returns a single comma‑separated String; split it to compare as an array.
        String[] excludedArray = excluded.split("\\s*,\\s*");
        assertArrayEquals(
                "Excluded protocols array does not match expected values",
                new String[] { "TLSv1", "TLSv1.1" },
                excludedArray);
    }
}
