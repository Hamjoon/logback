package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getExcludedProtocols_6_SBDTest {

    @Test
    public void testGetExcludedProtocols() {
        // Create a fresh configuration instance.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. Verify the default value (no protocols have been excluded yet).
        assertNull("The default excluded protocols should be null", config.getExcludedProtocols());

        // 2. Define a comma‑separated list of protocols to exclude.
        String expected = "TLSv1,TLSv1.1";

        // 3. Apply the configuration via the public setter.
        config.setExcludedProtocols(expected);

        // 4. The getter must return exactly the string that was set.
        assertEquals("The getter should return the value supplied to the setter",
                     expected, config.getExcludedProtocols());
    }
}
