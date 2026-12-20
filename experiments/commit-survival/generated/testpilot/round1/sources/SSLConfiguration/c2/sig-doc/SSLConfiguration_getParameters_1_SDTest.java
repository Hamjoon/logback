package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLConfiguration_getParameters_1_SDTest {

    @Test
    public void testGetParameters() {
        // Create a fresh SSLConfiguration instance.
        SSLConfiguration config = new SSLConfiguration();

        // 1. When no parameters have been set, getParameters() should return a non‑null
        //    default SSLParametersConfiguration instance.
        SSLParametersConfiguration defaultParams = config.getParameters();
        assertNotNull("Default parameters should not be null", defaultParams);

        // The default instance should be of the expected type.
        assertTrue("Default parameters should be an instance of SSLParametersConfiguration",
                defaultParams instanceof SSLParametersConfiguration);

        // 2. After explicitly setting a custom SSLParametersConfiguration, the same
        //    instance must be returned by getParameters().
        SSLParametersConfiguration customParams = new SSLParametersConfiguration();
        config.setParameters(customParams);
        SSLParametersConfiguration retrieved = config.getParameters();
        assertSame("Custom parameters should be returned after being set", customParams, retrieved);
    }
}
