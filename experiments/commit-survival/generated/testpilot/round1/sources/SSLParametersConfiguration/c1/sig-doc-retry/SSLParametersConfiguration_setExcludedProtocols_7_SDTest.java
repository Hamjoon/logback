package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;

/**
 * Tests for {@link SSLParametersConfiguration#setExcludedProtocols(String)}.
 *
 * The original test expected {@code getExcludedProtocols()} to return a {@code String[]},
 * but in the current Logback version it returns a {@code String} (a comma‑separated list).
 * This test has been adapted to work with that API while still verifying the same
 * functional contract.
 */
public class SSLParametersConfiguration_setExcludedProtocols_7_SDTest {

    @Test
    public void testSetExcludedProtocols() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. Normal comma‑separated list
        config.setExcludedProtocols("TLSv1,TLSv1.1");
        String excludedStr = config.getExcludedProtocols();
        assertNotNull("Excluded protocols should not be null for a valid input", excludedStr);
        String[] excluded = excludedStr.split("\\s*,\\s*");
        assertEquals("There should be exactly 2 excluded protocols", 2, excluded.length);
        assertThat("Excluded protocols should contain TLSv1 and TLSv1.1 (order independent)",
                Arrays.asList(excluded), Matchers.containsInAnyOrder("TLSv1", "TLSv1.1"));

        // 2. Whitespace handling around tokens
        config.setExcludedProtocols(" TLSv1.2 ,  SSLv3 ");
        excludedStr = config.getExcludedProtocols();
        assertNotNull("Excluded protocols should not be null when whitespace is present", excludedStr);
        excluded = excludedStr.split("\\s*,\\s*");
        assertEquals("Whitespace should be trimmed, resulting in 2 entries", 2, excluded.length);
        assertThat("Whitespace should be trimmed correctly",
                Arrays.asList(excluded), Matchers.containsInAnyOrder("TLSv1.2", "SSLv3"));

        // 3. Empty string should yield an empty array (not null)
        config.setExcludedProtocols("");
        excludedStr = config.getExcludedProtocols();
        assertNotNull("Empty string should result in a non‑null empty string", excludedStr);
        assertEquals("Empty string should be exactly \"\"", "", excludedStr);
        excluded = excludedStr.isEmpty() ? new String[0] : excludedStr.split("\\s*,\\s*");
        assertEquals("Empty string should produce an array of length 0", 0, excluded.length);

        // 4. Null input should reset the value to null
        config.setExcludedProtocols(null);
        excludedStr = config.getExcludedProtocols();
        assertNull("Null input should reset excluded protocols to null", excludedStr);
    }
}
