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
        String excluded = config.getExcludedProtocols();
        assertNotNull("Resulting string should not be null", excluded);

        // Split and trim the result to obtain the individual protocol names
        String[] raw = excluded.split(",");
        String[] trimmed = new String[raw.length];
        for (int i = 0; i < raw.length; i++) {
            trimmed[i] = raw[i].trim();
        }

        assertEquals("Should have three entries", 3, trimmed.length);
        assertArrayEquals(new String[]{"TLSv1", "TLSv1.1", "TLSv1.2"}, trimmed);

        // Empty string should yield a null (or empty) result
        config.setExcludedProtocols("");
        excluded = config.getExcludedProtocols();
        assertTrue("Empty string should produce null or empty string",
                excluded == null || excluded.isEmpty());

        // Null input should also yield a null (or empty) result
        config.setExcludedProtocols(null);
        excluded = config.getExcludedProtocols();
        assertTrue("Null input should produce null or empty string",
                excluded == null || excluded.isEmpty());
    }
}
