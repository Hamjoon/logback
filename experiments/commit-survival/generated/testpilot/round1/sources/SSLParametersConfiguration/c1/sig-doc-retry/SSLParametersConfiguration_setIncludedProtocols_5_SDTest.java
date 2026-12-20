package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SSLParametersConfiguration#setIncludedProtocols(String)}.
 */
public class SSLParametersConfiguration_setIncludedProtocols_5_SDTest {

    @Test
    public void testSetIncludedProtocols() {
        // Arrange
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Act – supply a comma‑separated list with irregular whitespace
        config.setIncludedProtocols(" TLSv1.2 ,TLSv1.3 ,  TLSv1.1 ");

        // Assert – the internal representation must contain the trimmed protocol names.
        // In the current Logback version getIncludedProtocols() returns a single
        // comma‑separated String, so we split it ourselves for the array‑based checks.
        String includedStr = config.getIncludedProtocols();
        assertNotNull("included protocols string should not be null", includedStr);

        // Split on commas and trim any surrounding whitespace.
        String[] included = includedStr.split("\\s*,\\s*");

        // The order must be preserved and whitespace must be stripped.
        assertArrayEquals(
                new String[] { "TLSv1.2", "TLSv1.3", "TLSv1.1" },
                included);

        // Additionally verify using Hamcrest for a more expressive check.
        assertThat(included, Matchers.arrayContaining("TLSv1.2", "TLSv1.3", "TLSv1.1"));
    }
}
