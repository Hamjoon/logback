package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setIncludedProtocols_5_SDTest {

    @Test
    public void testSetIncludedProtocols() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Simple comma‑separated list – verify trimming and order
        config.setIncludedProtocols("TLSv1.2, TLSv1.3");
        String[] included = config.getIncludedProtocols();
        assertNotNull("Result should not be null", included);
        assertEquals("Should contain two protocols", 2, included.length);
        assertEquals("First protocol should be TLSv1.2", "TLSv1.2", included[0]);
        assertEquals("Second protocol should be TLSv1.3", "TLSv1.3", included[1]);

        // List with irregular spacing – ensure all entries are trimmed correctly
        config.setIncludedProtocols("  TLSv1.1 ,TLSv1.2  ,  TLSv1.3 ");
        included = config.getIncludedProtocols();
        assertArrayEquals("Protocols should be trimmed and in the same order",
                new String[] { "TLSv1.1", "TLSv1.2", "TLSv1.3" }, included);

        // Null input – the configuration should clear the stored value (null)
        config.setIncludedProtocols(null);
        assertNull("Null input should result in a null array", config.getIncludedProtocols());

        // Empty string – should be treated as an empty array (no protocols)
        config.setIncludedProtocols("");
        included = config.getIncludedProtocols();
        assertNotNull("Empty string should yield a non‑null array", included);
        assertEquals("Empty string should result in zero length array", 0, included.length);
    }
}
