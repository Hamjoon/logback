package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setExcludedProtocols_7_STest {

    @Test
    public void testSetExcludedProtocols() {
        // Arrange
        SSLParametersConfiguration config = new SSLParametersConfiguration();
        String protocols = "TLSv1, TLSv1.1, TLSv1.2";

        // Act
        config.setExcludedProtocols(protocols);

        // Assert
        String[] expected = new String[] { "TLSv1", "TLSv1.1", "TLSv1.2" };
        assertArrayEquals("The excluded protocols should be split and stored correctly",
                expected, config.getExcludedProtocols());
    }
}
