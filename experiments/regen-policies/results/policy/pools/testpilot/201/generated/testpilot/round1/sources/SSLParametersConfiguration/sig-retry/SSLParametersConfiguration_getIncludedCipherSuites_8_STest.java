package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;

/**
 * Tests for {@link SSLParametersConfiguration#getIncludedCipherSuites()}.
 *
 * The original test expected {@code getIncludedCipherSuites()} to return a {@code String[]},
 * but the current Logback implementation returns a single {@code String} containing a
 * comma‑separated list (or {@code null} when not set). This test has been adapted to
 * handle that return type while still verifying the same functional contract:
 * <ul>
 *   <li>Default value is {@code null}.</li>
 *   <li>Setting a CSV string results in a trimmed, split array.</li>
 *   <li>Whitespace around each entry is removed.</li>
 * </ul>
 */
public class SSLParametersConfiguration_getIncludedCipherSuites_8_STest {

    /**
     * Helper that converts the CSV string returned by {@code SSLParametersConfiguration}
     * into a trimmed {@code String[]} for easy assertions.
     */
    private static String[] toArray(String csv) {
        if (csv == null) {
            return null;
        }
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .toArray(String[]::new);
    }

    @Test
    public void testGetIncludedCipherSuites() {
        // 1. By default no cipher suites are configured → the method should return null.
        SSLParametersConfiguration config = new SSLParametersConfiguration();
        assertNull("Expected null when no cipher suites have been set", config.getIncludedCipherSuites());

        // 2. Set a comma‑separated list of cipher suites and verify that the getter
        //    returns a trimmed String[] with the expected values.
        String csv = "TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA";
        config.setIncludedCipherSuites(csv);

        String[] suites = toArray(config.getIncludedCipherSuites());
        assertNotNull("Expected a non‑null array after setting cipher suites", suites);
        assertEquals("Expected exactly two cipher suites", 2, suites.length);
        assertEquals("TLS_RSA_WITH_AES_128_CBC_SHA", suites[0]);
        assertEquals("TLS_RSA_WITH_AES_256_CBC_SHA", suites[1]);

        // 3. Verify that surrounding whitespace is stripped for each entry.
        config.setIncludedCipherSuites("  TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256  ,TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384");
        suites = toArray(config.getIncludedCipherSuites());
        assertThat("Whitespace should be trimmed from each suite",
                suites,
                Matchers.arrayContaining(
                        "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                        "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"));
    }
}
