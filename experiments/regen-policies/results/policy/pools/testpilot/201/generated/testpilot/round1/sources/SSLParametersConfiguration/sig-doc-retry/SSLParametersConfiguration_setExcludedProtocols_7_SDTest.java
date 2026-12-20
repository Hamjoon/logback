package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setExcludedProtocols_7_SDTest {

    @Test
    public void testSetExcludedProtocols() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. Null input should result in a null excluded‑protocols value
        config.setExcludedProtocols(null);
        assertNull("Excluded protocols should be null when set to null", config.getExcludedProtocols());

        // 2. Empty string input should also result in a null excluded‑protocols value
        config.setExcludedProtocols("");
        assertNull("Excluded protocols should be null when set to empty string", config.getExcludedProtocols());

        // 3. Normal comma‑separated string (with whitespace) should be parsed correctly
        String protocols = "TLSv1, TLSv1.1 ,TLSv1.2";
        config.setExcludedProtocols(protocols);
        String excluded = config.getExcludedProtocols();

        assertNotNull("Excluded protocols string should not be null after setting a valid value", excluded);

        // Split the returned string the same way the implementation does
        String[] excludedArray = excluded.split("\\s*,\\s*");

        assertEquals("Excluded protocols array should contain exactly three entries", 3, excludedArray.length);
        assertArrayEquals("Excluded protocols should be trimmed and preserve order",
                new String[] { "TLSv1", "TLSv1.1", "TLSv1.2" }, excludedArray);
    }
}
