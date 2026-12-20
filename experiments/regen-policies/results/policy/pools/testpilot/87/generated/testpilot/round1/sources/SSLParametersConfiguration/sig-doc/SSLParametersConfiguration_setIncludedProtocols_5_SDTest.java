package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setIncludedProtocols_5_SDTest {

    @Test
    public void testSetIncludedProtocols() {
        // Arrange
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Act
        config.setIncludedProtocols("TLSv1.2, TLSv1.3");

        // Assert
        String[] expected = new String[] { "TLSv1.2", "TLSv1.3" };
        assertArrayEquals("The included protocols should be parsed and stored correctly",
                expected, config.getIncludedProtocols());
    }
}
