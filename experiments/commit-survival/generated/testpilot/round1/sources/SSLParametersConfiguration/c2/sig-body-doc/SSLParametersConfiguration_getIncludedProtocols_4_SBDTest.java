package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getIncludedProtocols_4_SBDTest {

    @Test
    public void testGetIncludedProtocols() {
        // Create a fresh configuration instance.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. Verify the default value is null (no protocols have been configured yet).
        assertNull("The default includedProtocols should be null", config.getIncludedProtocols());

        // 2. Configure a comma‑separated list of protocols.
        String expected = "TLSv1.2,TLSv1.3";
        config.setIncludedProtocols(expected);

        // 3. The getter must return exactly the string that was set.
        assertEquals("The getter should return the value supplied via the setter",
                     expected, config.getIncludedProtocols());
    }
}
