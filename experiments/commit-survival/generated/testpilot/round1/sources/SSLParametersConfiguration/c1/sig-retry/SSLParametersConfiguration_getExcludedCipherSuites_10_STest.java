package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;

public class SSLParametersConfiguration_getExcludedCipherSuites_10_STest {

    @Test
    public void testGetExcludedCipherSuites() {
        // 1. Verify default behaviour (no configuration)
        SSLParametersConfiguration defaultConfig = new SSLParametersConfiguration();
        assertNull("When not set, excluded cipher suites should be null",
                defaultConfig.getExcludedCipherSuites());

        // 2. Set a comma‑separated list and verify parsing
        SSLParametersConfiguration config = new SSLParametersConfiguration();
        String csv = "TLS_RSA_WITH_AES_128_CBC_SHA,TLS_RSA_WITH_AES_256_CBC_SHA";
        config.setExcludedCipherSuites(csv);

        // The getter returns a CSV string, not an array.
        String suitesCsv = config.getExcludedCipherSuites();

        assertNotNull("Excluded cipher suites should not be null after setting a value", suitesCsv);

        // Split the CSV into an array for easier assertions.
        String[] suites = suitesCsv.split("\\s*,\\s*");

        assertEquals("Exactly two cipher suites should be returned", 2, suites.length);
        // Order is not guaranteed – use a matcher that ignores ordering
        assertThat("Returned cipher suites should match the supplied list",
                Arrays.asList(suites),
                Matchers.containsInAnyOrder(
                        "TLS_RSA_WITH_AES_128_CBC_SHA",
                        "TLS_RSA_WITH_AES_256_CBC_SHA"));
    }
}
