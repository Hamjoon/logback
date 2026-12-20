package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getIncludedProtocols_4_SDTest {

    @Test
    public void testGetIncludedProtocols() {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default no protocols are configured – the getter should return null
        assertNull("Expected null when no included protocols are set", config.getIncludedProtocols());

        // Set a comma‑separated list with surrounding whitespace
        config.setIncludedProtocols(" TLSv1 , TLSv1.2 ");

        // The getter returns exactly what was set (the current implementation does not trim)
        String expected = " TLSv1 , TLSv1.2 ";
        assertEquals("Included protocols should be returned exactly as set", expected, config.getIncludedProtocols());

        // Setting a single protocol should be returned unchanged (no extra commas)
        config.setIncludedProtocols("TLSv1.3");
        assertEquals("Single protocol should be returned as‑is", "TLSv1.3", config.getIncludedProtocols());
    }
}
