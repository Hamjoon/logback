package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setIncludedProtocols_5_STest {

    @Test
    public void testSetIncludedProtocols() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // 1. Normal comma‑separated list
        cfg.setIncludedProtocols("TLSv1.2,TLSv1.3");
        assertEquals(
                "TLSv1.2,TLSv1.3",
                cfg.getIncludedProtocols()
        );

        // 2. List with surrounding whitespace – the implementation stores the string as‑is
        cfg.setIncludedProtocols("  TLSv1.1  ,  TLSv1.2  ,TLSv1.3  ");
        assertEquals(
                "  TLSv1.1  ,  TLSv1.2  ,TLSv1.3  ",
                cfg.getIncludedProtocols()
        );

        // 3. Empty string – should result in a non‑null empty string
        cfg.setIncludedProtocols("");
        assertNotNull("Empty string should give a non‑null value", cfg.getIncludedProtocols());
        assertEquals("Empty string should give an empty string", "", cfg.getIncludedProtocols());

        // 4. Null argument – should clear the configuration (null value)
        cfg.setIncludedProtocols(null);
        assertNull("Null argument should set the internal value to null", cfg.getIncludedProtocols());
    }
}
