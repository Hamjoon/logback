package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getIncludedProtocols_4_SBTest {

    @Test
    public void testGetIncludedProtocols() {
        // Create a fresh configuration instance
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // By default the includedProtocols field should be null
        assertNull("Default includedProtocols should be null", cfg.getIncludedProtocols());

        // Define a sample protocol list
        String protocols = "TLSv1.2,TLSv1.3";

        // Set the included protocols using the public setter
        cfg.setIncludedProtocols(protocols);

        // Verify that the getter returns exactly the value that was set
        assertEquals("Getter should return the value set via setter", protocols, cfg.getIncludedProtocols());

        // Change the value to a single protocol and verify again
        String singleProtocol = "TLSv1.2";
        cfg.setIncludedProtocols(singleProtocol);
        assertEquals("Getter should reflect the updated value", singleProtocol, cfg.getIncludedProtocols());
    }
}
