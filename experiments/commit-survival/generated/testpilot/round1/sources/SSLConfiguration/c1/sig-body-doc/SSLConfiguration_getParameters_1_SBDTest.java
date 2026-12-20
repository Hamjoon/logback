package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLConfiguration#getParameters()}.
 */
public class SSLConfiguration_getParameters_1_SBDTest {

    @Test
    public void testGetParameters() throws Exception {
        // Create a fresh configuration – no parameters have been set yet.
        SSLConfiguration config = new SSLConfiguration();

        // First call should lazily create a default SSLParametersConfiguration instance.
        SSLConfiguration.SSLParametersConfiguration params1 = config.getParameters();
        assertNotNull("The returned parameters object should not be null", params1);

        // Subsequent calls must return the same instance (no new objects created).
        SSLConfiguration.SSLParametersConfiguration params2 = config.getParameters();
        assertSame("Subsequent calls should return the same parameters instance", params1, params2);

        // Replace the internal 'parameters' field with a mock to verify that the getter
        // returns the exact object that is stored.
        SSLConfiguration.SSLParametersConfiguration mockParams =
                Mockito.mock(SSLConfiguration.SSLParametersConfiguration.class);
        Field parametersField = SSLConfiguration.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(config, mockParams);

        // The getter should now return the mock we injected.
        SSLConfiguration.SSLParametersConfiguration params3 = config.getParameters();
        assertSame("Getter should return the injected mock parameters object", mockParams, params3);
    }
}
