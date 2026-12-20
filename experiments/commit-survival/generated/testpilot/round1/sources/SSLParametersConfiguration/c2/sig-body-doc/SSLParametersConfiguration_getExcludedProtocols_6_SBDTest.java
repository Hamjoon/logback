package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getExcludedProtocols_6_SBDTest {

    @Test
    public void testGetExcludedProtocols() {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default no protocols are excluded
        assertNull("Expected excluded protocols to be null before any configuration", config.getExcludedProtocols());

        // Define a comma‑separated list of protocols to exclude
        String excluded = "TLSv1,TLSv1.1";

        // Apply the configuration (the class provides a standard setter)
        config.setExcludedProtocols(excluded);

        // Verify that the getter returns exactly what was set
        assertEquals("The getter should return the value supplied via the setter",
                     excluded, config.getExcludedProtocols());
    }
}
