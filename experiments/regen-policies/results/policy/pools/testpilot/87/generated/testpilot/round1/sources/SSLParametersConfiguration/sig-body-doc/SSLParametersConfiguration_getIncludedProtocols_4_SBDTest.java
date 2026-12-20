package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getIncludedProtocols_4_SBDTest {

    @Test
    public void testGetIncludedProtocols() {
        // Create a fresh configuration instance.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default no protocols are configured, the getter should return null.
        assertNull("Expected includedProtocols to be null before any configuration", config.getIncludedProtocols());

        // Define a comma‑separated list of protocols and set it.
        String expectedProtocols = "TLSv1.2,TLSv1.3";
        config.setIncludedProtocols(expectedProtocols);

        // The getter must now return exactly the value that was set.
        assertEquals("Getter should return the value supplied via the setter",
                     expectedProtocols, config.getIncludedProtocols());
    }
}
