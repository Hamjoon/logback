package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setIncludedProtocols_5_STest {

    @Test
    public void testSetIncludedProtocols() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // 1. Normal comma‑separated list
        cfg.setIncludedProtocols("TLSv1.2,TLSv1.3");
        assertArrayEquals(
                new String[] { "TLSv1.2", "TLSv1.3" },
                cfg.getIncludedProtocols()
        );

        // 2. List with surrounding whitespace – whitespace should be trimmed
        cfg.setIncludedProtocols("  TLSv1.1  ,  TLSv1.2  ,TLSv1.3  ");
        assertArrayEquals(
                new String[] { "TLSv1.1", "TLSv1.2", "TLSv1.3" },
                cfg.getIncludedProtocols()
        );

        // 3. Empty string – should result in an empty array (not null)
        cfg.setIncludedProtocols("");
        assertNotNull("Empty string should give a non‑null array", cfg.getIncludedProtocols());
        assertEquals("Empty string should give an empty array", 0, cfg.getIncludedProtocols().length);

        // 4. Null argument – should clear the configuration (null array)
        cfg.setIncludedProtocols(null);
        assertNull("Null argument should set the internal array to null", cfg.getIncludedProtocols());
    }
}
