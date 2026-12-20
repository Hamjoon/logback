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

        // Assert – the internal array must contain the trimmed protocol names
        String[] included = config.getIncludedProtocols();
        assertNotNull("included protocols array should not be null", included);
        // The order must be preserved and whitespace must be stripped
        assertArrayEquals(
                new String[] { "TLSv1.2", "TLSv1.3", "TLSv1.1" },
                included);

        // Additionally verify using Hamcrest for a more expressive check
        assertThat(included, Matchers.arrayContaining("TLSv1.2", "TLSv1.3", "TLSv1.1"));
    }
}
