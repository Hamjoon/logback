package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_getIncludedProtocols_4_SBTest {

    @Test
    public void testGetIncludedProtocols() {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. Verify the default value is null (no protocols have been configured yet)
        assertNull("Expected includedProtocols to be null before any configuration", config.getIncludedProtocols());

        // 2. Configure a set of protocols and verify the getter returns exactly what was set
        String expectedProtocols = "TLSv1.2,TLSv1.3";
        config.setIncludedProtocols(expectedProtocols);
        assertEquals("Getter should return the value supplied via the setter",
                     expectedProtocols,
                     config.getIncludedProtocols());
    }
}
