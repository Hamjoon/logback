package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getExcludedProtocols_6_STest {

    @Test
    public void testGetExcludedProtocols() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // 1. When nothing is configured the method should return null
        assertNull("Expected null when no excluded protocols are set", cfg.getExcludedProtocols());

        // 2. Simple comma‑separated list should be returned unchanged
        cfg.setExcludedProtocols("TLSv1,TLSv1.1");
        assertEquals("TLSv1,TLSv1.1", cfg.getExcludedProtocols());

        // 3. Whitespace around entries must be trimmed and the result re‑joined with commas
        cfg.setExcludedProtocols(" TLSv1 , TLSv1.2 ");
        assertEquals("TLSv1,TLSv1.2", cfg.getExcludedProtocols());
    }
}
