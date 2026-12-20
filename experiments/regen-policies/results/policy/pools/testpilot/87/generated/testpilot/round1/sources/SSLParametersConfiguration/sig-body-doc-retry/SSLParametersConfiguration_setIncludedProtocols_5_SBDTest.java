package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setIncludedProtocols_5_SBDTest {

    @Test
    public void testSetIncludedProtocols() {
        // Arrange
        SSLParametersConfiguration config = new SSLParametersConfiguration();
        String protocols = "TLSv1.2, TLSv1.3";

        // Act
        config.setIncludedProtocols(protocols);

        // Assert
        // The configuration stores the protocols as a single comma‑separated string
        // (without the surrounding spaces). Therefore we compare the resulting
        // string with the expected value after normalising it.
        String expected = "TLSv1.2,TLSv1.3";
        assertEquals("The included protocols should be parsed and trimmed correctly",
                expected, config.getIncludedProtocols());
    }
}
