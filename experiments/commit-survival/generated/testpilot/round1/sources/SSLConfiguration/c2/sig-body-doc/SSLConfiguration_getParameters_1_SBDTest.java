package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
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
        SSLParametersConfiguration first = config.getParameters();
        assertNotNull("The returned parameters object must not be null", first);

        // Subsequent calls must return the *same* instance (no new objects created).
        SSLParametersConfiguration second = config.getParameters();
        assertSame("Subsequent calls should return the same instance", first, second);

        // Replace the internal 'parameters' field with a mock to verify that the getter
        // returns exactly what is stored when it is already initialised.
        SSLParametersConfiguration mockParams = Mockito.mock(SSLParametersConfiguration.class);
        Field parametersField = SSLConfiguration.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(config, mockParams);

        // Now the getter must return the mock we injected.
        SSLParametersConfiguration afterInjection = config.getParameters();
        assertSame("When parameters are already set, getParameters() must return that instance",
                mockParams, afterInjection);
    }
}
