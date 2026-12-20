package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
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

        // Retrieve the parsed array
        String[] included = config.getIncludedProtocols();

        // Verify that the array contains exactly the two protocols in the order supplied
        assertNotNull("Included protocols array should not be null after setting a value", included);
        assertArrayEquals("The included protocols were not parsed correctly",
                new String[] { "TLSv1.2", "TLSv1.3" }, included);
    }
}
