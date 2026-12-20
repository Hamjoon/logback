package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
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
        SSLParametersConfiguration first = config.getParameters();
        assertNotNull("The returned parameters object should not be null", first);

        // Subsequent calls must return the same instance (no new objects created).
        SSLParametersConfiguration second = config.getParameters();
        assertSame("Subsequent calls should return the same instance", first, second);

        // Now replace the internal 'parameters' field with a custom instance via reflection.
        SSLParametersConfiguration custom = new SSLParametersConfiguration();
        Field parametersField = SSLConfiguration.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(config, custom);

        // The getter should now return the custom instance we injected.
        SSLParametersConfiguration afterInjection = config.getParameters();
        assertSame("After injection, getter should return the custom instance", custom, afterInjection);
    }
}
