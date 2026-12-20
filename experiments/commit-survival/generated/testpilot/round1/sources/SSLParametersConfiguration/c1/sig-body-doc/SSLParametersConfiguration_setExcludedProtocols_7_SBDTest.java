package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setExcludedProtocols_7_SBDTest {

    @Test
    public void testSetExcludedProtocols() {
        // Arrange
        SSLParametersConfiguration config = new SSLParametersConfiguration();
        String protocols = "TLSv1,TLSv1.1,TLSv1.2";

        // Act
        config.setExcludedProtocols(protocols);

        // Assert
        // The getter should return exactly the string that was set.
        assertEquals("The excluded protocols string should be stored unchanged",
                     protocols, config.getExcludedProtocols());

        // The internal array representation (if any) should reflect the split values.
        // SSLParametersConfiguration lazily creates the array; we can verify it via the public method.
        String[] expectedArray = protocols.split("\\s*,\\s*");
        assertArrayEquals("The excluded protocols array should match the split string",
                          expectedArray, config.getExcludedProtocolsArray());
    }
}
