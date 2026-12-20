package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getIncludedProtocols_4_SDTest {

    @Test
    public void testGetIncludedProtocols() {
        // Create a fresh configuration instance.
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // By default no protocols are configured, so the getter should return null.
        assertNull("Expected no included protocols by default", cfg.getIncludedProtocols());

        // Set a comma‑separated list of protocols.
        String protocols = "TLSv1,TLSv1.2";
        cfg.setIncludedProtocols(protocols);

        // The getter must return exactly the string that was set.
        assertEquals("The included protocols string should be returned unchanged",
                     protocols, cfg.getIncludedProtocols());

        // Setting an empty string should be treated as an empty configuration (empty string).
        cfg.setIncludedProtocols("");
        assertEquals("Empty string should be interpreted as an empty configuration",
                     "", cfg.getIncludedProtocols());

        // Setting a string with surrounding whitespace should be trimmed.
        cfg.setIncludedProtocols("  TLSv1.3  ");
        assertEquals("Whitespace should be trimmed from the configured protocols",
                     "TLSv1.3", cfg.getIncludedProtocols());
    }
}
