package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLConfiguration#setParameters(SSLParametersConfiguration)}.
 */
public class SSLConfiguration_setParameters_2_SBDTest {

    @Test
    public void testSetParameters() throws Exception {
        // Arrange: create a SSLConfiguration instance and a mock SSLParametersConfiguration
        SSLConfiguration config = new SSLConfiguration();
        SSLParametersConfiguration mockParams = Mockito.mock(SSLParametersConfiguration.class);

        // Act: set the parameters
        config.setParameters(mockParams);

        // Assert: the internal 'parameters' field should now reference the mock object.
        // Use reflection to access the private field (in case a public getter is not available).
        Field field = SSLConfiguration.class.getDeclaredField("parameters");
        field.setAccessible(true);
        Object actual = field.get(config);

        assertSame("The parameters field should be set to the provided instance", mockParams, actual);
    }
}
