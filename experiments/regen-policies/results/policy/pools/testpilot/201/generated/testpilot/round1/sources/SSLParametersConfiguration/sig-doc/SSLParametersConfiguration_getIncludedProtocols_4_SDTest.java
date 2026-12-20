package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getIncludedProtocols_4_SDTest {

    @Test
    public void testGetIncludedProtocols() {
        // Create a fresh configuration instance.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default no protocols are configured, so the getter should return null.
        assertNull("Expected null when no included protocols are set", config.getIncludedProtocols());

        // Define a comma‑separated list of protocols.
        String protocols = "TLSv1.2,TLSv1.3";

        // Set the included protocols.
        config.setIncludedProtocols(protocols);

        // The getter should now return exactly the string that was set.
        assertEquals("The included protocols should match the value set via setIncludedProtocols",
                protocols, config.getIncludedProtocols());
    }
}
