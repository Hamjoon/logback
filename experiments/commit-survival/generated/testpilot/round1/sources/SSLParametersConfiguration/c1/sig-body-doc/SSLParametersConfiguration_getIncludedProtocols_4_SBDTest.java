package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getIncludedProtocols_4_SBDTest {

    @Test
    public void testGetIncludedProtocols() {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default the includedProtocols field should be null
        assertNull("Default includedProtocols should be null", config.getIncludedProtocols());

        // Set a known comma‑separated list of protocols
        String protocols = "TLSv1,TLSv1.2,TLSv1.3";
        config.setIncludedProtocols(protocols);

        // The getter must return exactly the value that was set
        assertEquals("Getter should return the value set via setter", protocols, config.getIncludedProtocols());
    }
}
