package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getIncludedProtocols_4_SBTest {

    @Test
    public void testGetIncludedProtocols() {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default the includedProtocols property should be null
        assertNull("includedProtocols should be null before any configuration", config.getIncludedProtocols());

        // Define a sample protocol list and set it
        String expectedProtocols = "TLSv1.2,TLSv1.3";
        config.setIncludedProtocols(expectedProtocols);

        // Verify that the getter returns exactly what was set
        assertEquals("includedProtocols getter should return the value set via setter",
                     expectedProtocols, config.getIncludedProtocols());
    }
}
