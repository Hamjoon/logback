package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getIncludedProtocols_4_SBDTest {

    @Test
    public void testGetIncludedProtocols() {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default the includedProtocols field should be null (no protocols configured)
        assertNull("Expected default includedProtocols to be null", config.getIncludedProtocols());

        // Define a comma‑separated list of protocols and set it
        String protocols = "TLSv1,TLSv1.2,TLSv1.3";
        config.setIncludedProtocols(protocols);

        // The getter should return exactly the string that was set
        assertEquals("Getter should return the value set via setter", protocols, config.getIncludedProtocols());

        // Changing the value should be reflected by the getter as well
        String newProtocols = "TLSv1.2";
        config.setIncludedProtocols(newProtocols);
        assertEquals("Getter should reflect the updated value", newProtocols, config.getIncludedProtocols());
    }
}
