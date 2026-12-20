package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setExcludedProtocols_7_SDTest {

    @Test
    public void testSetExcludedProtocols() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // Normal comma‑separated list with irregular whitespace
        cfg.setExcludedProtocols("TLSv1, TLSv1.1 ,TLSv1.2");
        String[] excluded = cfg.getExcludedProtocols();

        assertNotNull("Excluded protocols array should not be null", excluded);
        assertEquals("There should be three excluded protocols", 3, excluded.length);
        assertArrayEquals("Protocols should be trimmed and in the given order",
                new String[] { "TLSv1", "TLSv1.1", "TLSv1.2" }, excluded);

        // Null input should result in a null internal array
        cfg.setExcludedProtocols(null);
        assertNull("Excluded protocols should be null after setting null", cfg.getExcludedProtocols());
    }
}
