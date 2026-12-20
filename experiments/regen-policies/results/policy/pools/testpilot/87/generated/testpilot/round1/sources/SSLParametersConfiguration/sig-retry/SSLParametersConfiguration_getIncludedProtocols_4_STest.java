package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getIncludedProtocols_4_STest {

    @Test
    public void testGetIncludedProtocols() {
        // Create a fresh configuration instance.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default no protocols are configured – the getter should return null.
        assertNull("Included protocols should be null before any configuration", config.getIncludedProtocols());

        // Configure a comma‑separated list of protocols.
        config.setIncludedProtocols("TLSv1.2, TLSv1.3");

        // Retrieve the configured protocols as a raw string.
        String raw = config.getIncludedProtocols();

        // Verify that the getter returns a non‑null string after setting.
        assertNotNull("Included protocols string should not be null after setting", raw);

        // Split the string on commas and trim whitespace to obtain the array representation.
        String[] included = raw.split("\\s*,\\s*");

        // Verify that the split produced the expected values.
        assertEquals("There should be exactly two protocols configured", 2, included.length);
        assertArrayEquals("The protocols should be split and trimmed correctly",
                new String[] { "TLSv1.2", "TLSv1.3" }, included);
    }
}
