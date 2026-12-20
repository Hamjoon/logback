package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setIncludedProtocols_5_STest {

    @Test
    public void testSetIncludedProtocols() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Test normal comma‑separated list with surrounding whitespace
        config.setIncludedProtocols(" TLSv1.2 , TLSv1.3 ");
        String[] protocols = config.getIncludedProtocols();
        assertNotNull("Included protocols should not be null after setting a non‑null value", protocols);
        assertEquals("There should be exactly two protocols parsed", 2, protocols.length);
        assertEquals("First protocol should be trimmed correctly", "TLSv1.2", protocols[0]);
        assertEquals("Second protocol should be trimmed correctly", "TLSv1.3", protocols[1]);

        // Test null input – the internal array should become null
        config.setIncludedProtocols(null);
        assertNull("Included protocols should be null after setting null", config.getIncludedProtocols());

        // Test empty string – should result in an empty array (OptionHelper returns empty array for "")
        config.setIncludedProtocols("");
        protocols = config.getIncludedProtocols();
        assertNotNull("Included protocols should not be null for empty string", protocols);
        assertEquals("Empty string should yield an empty array", 0, protocols.length);
    }
}
