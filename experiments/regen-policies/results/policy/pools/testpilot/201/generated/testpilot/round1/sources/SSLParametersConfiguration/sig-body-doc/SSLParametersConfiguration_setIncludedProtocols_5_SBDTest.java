package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setIncludedProtocols_5_SBDTest {

    @Test
    public void testSetIncludedProtocols() {
        // Arrange: create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Act: set a comma‑separated list of protocols
        String protocols = "TLSv1.2,TLSv1.3";
        config.setIncludedProtocols(protocols);

        // Assert: the internal state reflects exactly what was supplied
        assertEquals("The includedProtocols field should contain the exact string passed to the setter",
                     protocols, config.getIncludedProtocols());

        // Additional sanity check: setting to null clears the field
        config.setIncludedProtocols(null);
        assertNull("Setting included protocols to null should result in a null field", 
                   config.getIncludedProtocols());

        // Additional sanity check: setting to an empty string results in an empty string (not null)
        config.setIncludedProtocols("");
        assertEquals("Setting included protocols to an empty string should store an empty string",
                     "", config.getIncludedProtocols());
    }
}
