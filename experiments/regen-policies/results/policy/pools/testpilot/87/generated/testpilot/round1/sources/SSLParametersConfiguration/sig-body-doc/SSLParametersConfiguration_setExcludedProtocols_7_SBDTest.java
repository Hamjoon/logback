package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setExcludedProtocols_7_SBDTest {

    @Test
    public void testSetExcludedProtocols() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Normal comma‑separated list with spaces
        config.setExcludedProtocols("TLSv1, TLSv1.1 ,TLSv1.2");
        String[] excluded = config.getExcludedProtocols();
        assertNotNull("Resulting array should not be null", excluded);
        assertEquals("Should have three entries", 3, excluded.length);
        assertArrayEquals(new String[]{"TLSv1", "TLSv1.1", "TLSv1.2"}, excluded);

        // Empty string should yield an empty array (not null)
        config.setExcludedProtocols("");
        excluded = config.getExcludedProtocols();
        assertNotNull("Empty string should produce a non‑null array", excluded);
        assertEquals("Empty string should produce an empty array", 0, excluded.length);

        // Null input should also yield an empty array
        config.setExcludedProtocols(null);
        excluded = config.getExcludedProtocols();
        assertNotNull("Null input should produce a non‑null array", excluded);
        assertEquals("Null input should produce an empty array", 0, excluded.length);
    }
}
