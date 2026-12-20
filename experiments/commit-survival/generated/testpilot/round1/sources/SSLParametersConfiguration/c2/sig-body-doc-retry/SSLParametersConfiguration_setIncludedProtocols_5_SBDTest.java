package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setIncludedProtocols_5_SBDTest {

    @Test
    public void testSetIncludedProtocols() {
        // Arrange: create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Act: set a comma‑separated list of protocols (including surrounding spaces)
        config.setIncludedProtocols(" TLSv1.2 , TLSv1.3 ");

        // Assert: the internal representation should be trimmed and stored correctly.
        // The current API returns a single String with the protocols joined by commas.
        String expected = "TLSv1.2,TLSv1.3";
        String actual = config.getIncludedProtocols();

        assertEquals("The included protocols should be parsed, trimmed and joined correctly",
                expected, actual);
    }
}
