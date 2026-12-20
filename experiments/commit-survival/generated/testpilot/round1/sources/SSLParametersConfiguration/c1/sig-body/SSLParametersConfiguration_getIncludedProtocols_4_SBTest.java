package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getIncludedProtocols_4_SBTest {

    @Test
    public void testGetIncludedProtocols() {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default the includedProtocols field should be null (no protocols configured)
        assertNull("Default included protocols should be null", config.getIncludedProtocols());

        // Define a sample protocol list
        String protocols = "TLSv1.2,TLSv1.3";

        // Set the included protocols using the public setter (if present)
        // The SSLParametersConfiguration class provides a setter for this property.
        config.setIncludedProtocols(protocols);

        // Verify that the getter returns exactly the value that was set
        assertEquals("Getter should return the value set via setter", protocols, config.getIncludedProtocols());
    }
}
