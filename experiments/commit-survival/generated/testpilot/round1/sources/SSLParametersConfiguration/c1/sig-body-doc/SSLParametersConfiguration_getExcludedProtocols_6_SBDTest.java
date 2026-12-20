package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getExcludedProtocols_6_SBDTest {

    @Test
    public void testGetExcludedProtocols() {
        // Create a fresh configuration instance.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default no protocols are excluded.
        assertNull("Excluded protocols should be null before any configuration", config.getExcludedProtocols());

        // Define a comma‑separated list of protocols to exclude.
        String excluded = "TLSv1,TLSv1.1";

        // Apply the configuration.
        config.setExcludedProtocols(excluded);

        // The getter must return exactly the string that was set.
        assertEquals("Getter should return the value supplied via the setter", excluded, config.getExcludedProtocols());

        // Changing the value should be reflected by the getter as well.
        String another = "SSLv3";
        config.setExcludedProtocols(another);
        assertEquals("Getter should reflect the most recent value set", another, config.getExcludedProtocols());
    }
}
