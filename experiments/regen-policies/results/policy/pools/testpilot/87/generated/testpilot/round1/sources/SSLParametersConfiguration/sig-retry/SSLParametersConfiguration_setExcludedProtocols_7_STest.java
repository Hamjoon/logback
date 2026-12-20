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
 * but the current Logback implementation returns a {@code String} (a comma‑separated
 * list) or {@code null}. This test has been adapted accordingly.
 */
public class SSLParametersConfiguration_setExcludedProtocols_7_STest {

    @Test
    public void testSetExcludedProtocols() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // 1. Passing {@code null} should result in a {@code null} excluded‑protocols string.
        cfg.setExcludedProtocols(null);
        String excludedWhenNull = cfg.getExcludedProtocols();
        assertNull("Excluded protocols should be null when null is supplied", excludedWhenNull);

        // 2. Passing a comma‑separated list (with spaces) must be split correctly.
        cfg.setExcludedProtocols("TLSv1, TLSv1.1 ,TLSv1.2");
        String excludedStr = cfg.getExcludedProtocols();

        assertNotNull("Excluded protocols string must not be null after setting a value", excludedStr);

        // Convert the comma‑separated string into an array, trimming whitespace.
        String[] excluded = Arrays.stream(excludedStr.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toArray(String[]::new);

        // The order is not guaranteed – use a matcher that ignores ordering.
        assertThat("Excluded protocols should contain the three supplied values",
                excluded, Matchers.arrayContainingInAnyOrder("TLSv1", "TLSv1.1", "TLSv1.2"));
    }
}
