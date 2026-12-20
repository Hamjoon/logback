package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;

public class SSLParametersConfiguration_getExcludedCipherSuites_10_SDTest {

    @Test
    public void testGetExcludedCipherSuites() {
        // Create a fresh configuration instance.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default no cipher suites are excluded.
        assertNull("Expected null when no excluded cipher suites have been set", config.getExcludedCipherSuites());

        // Define a comma‑separated list (including spaces) of cipher suites to exclude.
        String suites = "TLS_DHE_RSA_WITH_AES_256_CBC_SHA, TLS_RSA_WITH_AES_128_CBC_SHA";

        // Apply the configuration.
        config.setExcludedCipherSuites(suites);

        // Retrieve the stored value.
        String result = config.getExcludedCipherSuites();

        // The result must not be null.
        assertNotNull("Result should not be null after setting excluded cipher suites", result);

        // Split both the original and the result on commas, trimming surrounding whitespace.
        String[] expected = suites.split("\\s*,\\s*");
        String[] actual   = result.split("\\s*,\\s*");

        // Verify that the same cipher suite names are present, regardless of ordering or whitespace.
        assertThat("The excluded cipher suites returned by getExcludedCipherSuites() should match the ones set",
                Arrays.asList(actual), Matchers.containsInAnyOrder(expected));
    }
}
