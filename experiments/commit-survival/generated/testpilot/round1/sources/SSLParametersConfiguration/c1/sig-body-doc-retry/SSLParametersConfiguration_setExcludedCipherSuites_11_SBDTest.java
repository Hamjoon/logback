package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;

public class SSLParametersConfiguration_setExcludedCipherSuites_11_SBDTest {

    @Test
    public void testSetExcludedCipherSuites() {
        // Arrange: create the configuration object
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Act: set a comma‑separated list of cipher suite names (including spaces)
        String cipherSuites = "TLS_RSA_WITH_AES_128_CBC_SHA, TLS_RSA_WITH_AES_256_CBC_SHA";
        config.setExcludedCipherSuites(cipherSuites);

        // Assert: the internal representation should be split and trimmed correctly
        String excluded = config.getExcludedCipherSuites();

        assertNotNull("Excluded cipher suites string should not be null", excluded);

        // Split the comma‑separated string into an array, trimming whitespace
        String[] excludedArray = OptionHelper.splitAndTrim(excluded, ",");

        assertEquals("There should be exactly two cipher suites", 2, excludedArray.length);
        // Verify that both expected values are present, order is not important
        assertThat(Arrays.asList(excludedArray),
                Matchers.containsInAnyOrder(
                        "TLS_RSA_WITH_AES_128_CBC_SHA",
                        "TLS_RSA_WITH_AES_256_CBC_SHA"));
    }
}
