package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;

/**
 * Tests for {@link SSLParametersConfiguration#setExcludedProtocols(String)}.
 */
public class SSLParametersConfiguration_setExcludedProtocols_7_SDTest {

    @Test
    public void testSetExcludedProtocols() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // --------------------------------------------------------------------
        // 1) Normal, comma‑separated list (including whitespace)
        // --------------------------------------------------------------------
        String protocols = "TLSv1, TLSv1.1,TLSv1.2";
        config.setExcludedProtocols(protocols);

        // Use the public accessor – it returns the parsed Set<String>.
        Set<String> excluded = config.getExcludedProtocols();

        Set<String> expected = new HashSet<>(Arrays.asList("TLSv1", "TLSv1.1", "TLSv1.2"));
        assertEquals("The excluded protocols should be parsed and trimmed correctly",
                     expected, excluded);

        // --------------------------------------------------------------------
        // 2) Empty string should clear the configuration (field becomes null)
        // --------------------------------------------------------------------
        config.setExcludedProtocols("");
        excluded = config.getExcludedProtocols();
        assertNull("An empty string should result in a null excludedProtocols field", excluded);

        // --------------------------------------------------------------------
        // 3) Null argument should also clear the configuration (field becomes null)
        // --------------------------------------------------------------------
        config.setExcludedProtocols(null);
        excluded = config.getExcludedProtocols();
        assertNull("A null argument should result in a null excludedProtocols field", excluded);
    }
}
