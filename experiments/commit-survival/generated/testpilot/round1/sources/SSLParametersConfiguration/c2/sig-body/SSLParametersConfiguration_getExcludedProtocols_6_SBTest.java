package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getExcludedProtocols_6_SBTest {

    @Test
    public void testGetExcludedProtocols() {
        // Arrange: create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Act & Assert: the default value should be null
        assertNull("Default excluded protocols should be null", config.getExcludedProtocols());

        // Arrange: define a comma‑separated list of protocols to exclude
        String excluded = "SSLv2,SSLv3,TLSv1";

        // Act: set the excluded protocols
        config.setExcludedProtocols(excluded);

        // Assert: the getter should return exactly the string that was set
        assertEquals("Getter should return the value set via setter", excluded, config.getExcludedProtocols());
    }
}
