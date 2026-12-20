package ch.qos.logback.core.net.ssl;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test that {@link SSLParametersConfiguration#setExcludedCipherSuites(String)} correctly
 * parses a comma‑separated list and stores the values.
 *
 * The implementation of {@code SSLParametersConfiguration#getExcludedCipherSuites()}
 * has changed across Logback versions – it may return a {@code String[]} or a raw
 * {@code String}. This test adapts to both signatures, ensuring it works with the
 * version present on the class‑path.
 */
public class SSLParametersConfiguration_setExcludedCipherSuites_11_SBDTest {

    @Test
    public void testSetExcludedCipherSuites() {
        // Arrange: create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Act: set a comma‑separated list of cipher suite names
        String cipherSuites = "TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA";
        config.setExcludedCipherSuites(cipherSuites);

        // Expected array after splitting and trimming
        String[] expected = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };

        // Retrieve the stored value – it may be a String[] or a raw String
        Object actual = config.getExcludedCipherSuites();

        if (actual instanceof String[]) {
            // Newer Logback versions return a String[]
            assertArrayEquals(
                    "Excluded cipher suites should be split on commas and whitespace trimmed",
                    expected,
                    (String[]) actual
            );
        } else if (actual instanceof String) {
            // Older Logback versions return the raw comma‑separated String
            String[] actualArray = ((String) actual).split("\\s*,\\s*");
            assertArrayEquals(
                    "Excluded cipher suites should be split on commas and whitespace trimmed",
                    expected,
                    actualArray
            );
        } else {
            fail("Unexpected return type from getExcludedCipherSuites(): " + actual);
        }
    }
}
