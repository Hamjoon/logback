package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLConfiguration_getParameters_1_SDTest {

    @Test
    public void testGetParameters() {
        // Create a fresh configuration instance
        SSLConfiguration config = new SSLConfiguration();

        // 1. When no parameters have been set, getParameters() must return a non‑null default object
        SSLParametersConfiguration defaultParams = config.getParameters();
        assertNotNull("Default SSLParametersConfiguration should not be null", defaultParams);

        // 2. After explicitly setting a parameters object, getParameters() must return the same instance
        SSLParametersConfiguration customParams = new SSLParametersConfiguration();
        config.setParameters(customParams);
        SSLParametersConfiguration retrievedParams = config.getParameters();
        assertSame("The retrieved parameters should be the same instance that was set",
                customParams, retrievedParams);
    }
}
