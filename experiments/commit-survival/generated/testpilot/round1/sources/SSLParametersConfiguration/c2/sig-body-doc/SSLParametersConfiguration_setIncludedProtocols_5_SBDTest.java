package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setIncludedProtocols_5_SBDTest {

    @Test
    public void testSetIncludedProtocols() {
        // Arrange: create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Act: set a comma‑separated list of protocols (including surrounding spaces)
        config.setIncludedProtocols(" TLSv1.2 , TLSv1.3 ");

        // Assert: the internal representation should be split, trimmed and stored correctly
        String[] expected = new String[] { "TLSv1.2", "TLSv1.3" };
        String[] actual = config.getIncludedProtocols();

        assertArrayEquals("The included protocols should be parsed and trimmed correctly",
                expected, actual);
    }
}
