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
        // Use the two‑argument overload to avoid compatibility issues with older JUnit versions
        assertArrayEquals(expected, config.getIncludedProtocols());
    }
}
