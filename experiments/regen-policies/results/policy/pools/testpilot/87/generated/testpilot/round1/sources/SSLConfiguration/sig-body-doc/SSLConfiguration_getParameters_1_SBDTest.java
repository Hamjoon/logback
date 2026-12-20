package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

public class SSLConfiguration_getParameters_1_SBDTest {

    @Test
    public void testGetParameters() throws Exception {
        // Create a fresh configuration – no parameters have been set yet.
        SSLConfiguration config = new SSLConfiguration();

        // First call should create a default SSLParametersConfiguration instance.
        SSLParametersConfiguration first = config.getParameters();
        assertNotNull("The returned parameters object should not be null", first);

        // Subsequent calls must return the same instance (caching behaviour).
        SSLParametersConfiguration second = config.getParameters();
        assertSame("Subsequent calls should return the same instance", first, second);

        // Replace the internal 'parameters' field with a mock to verify that the getter
        // returns the injected object.
        SSLParametersConfiguration mockParams = Mockito.mock(SSLParametersConfiguration.class);
        Field parametersField = SSLConfiguration.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        parametersField.set(config, mockParams);

        SSLParametersConfiguration third = config.getParameters();
        assertSame("When a parameters object is already set, getParameters should return it", mockParams, third);
    }
}
