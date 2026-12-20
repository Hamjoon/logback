package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLConfiguration_getParameters_1_SDTest {

    @Test
    public void testGetParameters() {
        // Create a fresh configuration – no parameters have been set yet.
        SSLConfiguration config = new SSLConfiguration();

        // The method must never return null; it should create a default
        // SSLParametersConfiguration instance when none is configured.
        assertNotNull("Default parameters should not be null", config.getParameters());

        // Prepare a custom parameters object.
        SSLParametersConfiguration customParams = new SSLParametersConfiguration();

        // Configure the SSLConfiguration to use the custom object.
        config.setParameters(customParams);

        // The getter must now return the exact instance that was set.
        assertSame("getParameters() should return the configured instance",
                customParams, config.getParameters());
    }
}
