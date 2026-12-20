package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getIncludedProtocols_4_STest {

    @Test
    public void testGetIncludedProtocols() {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default no protocols are configured, the method should return null
        assertNull("Expected null when no included protocols are set", config.getIncludedProtocols());

        // Set a comma‑separated list of protocols
        config.setIncludedProtocols("TLSv1.2,TLSv1.3");

        // Retrieve the stored value (as a String in this version of the API)
        String included = config.getIncludedProtocols();

        // Verify that the stored string matches the value we set
        assertNotNull("Included protocols string should not be null after setting a value", included);
        assertEquals("The included protocols string was not stored correctly",
                "TLSv1.2,TLSv1.3", included);
    }
}
