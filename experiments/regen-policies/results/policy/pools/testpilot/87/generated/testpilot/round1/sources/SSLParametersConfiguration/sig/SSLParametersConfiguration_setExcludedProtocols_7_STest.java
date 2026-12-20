package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SSLParametersConfiguration#setExcludedProtocols(String)}.
 */
public class SSLParametersConfiguration_setExcludedProtocols_7_STest {

    @Test
    public void testSetExcludedProtocols() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // 1. Passing {@code null} should result in an empty excluded‑protocols array.
        cfg.setExcludedProtocols(null);
        String[] excludedWhenNull = cfg.getExcludedProtocols();
        assertNotNull("Excluded protocols array must never be null", excludedWhenNull);
        assertEquals("Excluded protocols array should be empty when null is supplied", 0, excludedWhenNull.length);

        // 2. Passing a comma‑separated list (with spaces) must be split correctly.
        cfg.setExcludedProtocols("TLSv1, TLSv1.1 ,TLSv1.2");
        String[] excluded = cfg.getExcludedProtocols();

        // The order is not guaranteed – use a matcher that ignores ordering.
        assertThat("Excluded protocols should contain the three supplied values",
                excluded, Matchers.arrayContainingInAnyOrder("TLSv1", "TLSv1.1", "TLSv1.2"));
    }
}
