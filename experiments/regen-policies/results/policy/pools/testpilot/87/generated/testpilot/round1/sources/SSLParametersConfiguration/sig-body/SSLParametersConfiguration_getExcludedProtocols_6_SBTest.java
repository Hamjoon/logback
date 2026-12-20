package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getExcludedProtocols_6_SBTest {

    @Test
    public void testGetExcludedProtocols() {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default no protocols are excluded
        assertNull("Excluded protocols should be null before any configuration", config.getExcludedProtocols());

        // Define a set of protocols to exclude
        String excluded = "SSLv3,TLSv1";

        // Apply the configuration using the public setter
        config.setExcludedProtocols(excluded);

        // Verify that the getter returns exactly what was set
        assertEquals("Getter should return the value supplied to the setter", excluded, config.getExcludedProtocols());

        // Change the value to another string (including whitespace) to ensure the getter reflects updates
        String anotherExcluded = " TLSv1.1 , TLSv1.2 ";
        config.setExcludedProtocols(anotherExcluded);
        assertEquals("Getter should reflect the most recent value set", anotherExcluded, config.getExcludedProtocols());
    }
}
