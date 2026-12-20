package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setExcludedProtocols_7_SDTest {

    @Test
    public void testSetExcludedProtocols() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // Normal comma‑separated list with irregular whitespace
        cfg.setExcludedProtocols("TLSv1, TLSv1.1 ,TLSv1.2");
        String excluded = cfg.getExcludedProtocols();

        assertNotNull("Excluded protocols string should not be null", excluded);
        // The implementation is expected to normalise the list by trimming whitespace
        // and joining the entries with a single comma.
        assertEquals("Protocols should be trimmed and joined by commas",
                "TLSv1,TLSv1.1,TLSv1.2", excluded);

        // Null input should result in a null internal value
        cfg.setExcludedProtocols(null);
        assertNull("Excluded protocols should be null after setting null", cfg.getExcludedProtocols());
    }
}
