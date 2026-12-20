package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setIncludedProtocols_5_STest {

    @Test
    public void testSetIncludedProtocols() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Test normal comma‑separated list with surrounding whitespace
        config.setIncludedProtocols(" TLSv1.2 , TLSv1.3 ");
        String raw = config.getIncludedProtocols();
        assertNotNull("Included protocols should not be null after setting a non‑null value", raw);

        // Split the raw string and trim each element to verify correct parsing
        String[] protocols = raw.split(",");
        assertEquals("There should be exactly two protocols parsed", 2, protocols.length);
        assertEquals("First protocol should be trimmed correctly", "TLSv1.2", protocols[0].trim());
        assertEquals("Second protocol should be trimmed correctly", "TLSv1.3", protocols[1].trim());

        // Test null input – the internal value should become null
        config.setIncludedProtocols(null);
        assertNull("Included protocols should be null after setting null", config.getIncludedProtocols());

        // Test empty string – should result in an empty string (the original implementation stores the raw value)
        config.setIncludedProtocols("");
        raw = config.getIncludedProtocols();
        assertNotNull("Included protocols should not be null for empty string", raw);
        assertEquals("Empty string should yield an empty string", "", raw);
    }
}
