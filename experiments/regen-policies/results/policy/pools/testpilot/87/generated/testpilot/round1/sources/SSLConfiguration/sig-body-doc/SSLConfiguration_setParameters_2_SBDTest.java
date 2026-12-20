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
        // Arrange: create the object under test and a mock parameter configuration
        SSLConfiguration config = new SSLConfiguration();
        SSLParametersConfiguration mockParams = Mockito.mock(SSLParametersConfiguration.class);

        // Act: invoke the method under test
        config.setParameters(mockParams);

        // Assert: the private field 'parameters' must now reference the mock instance.
        // Use reflection to avoid depending on a public getter (if any).
        Field parametersField = SSLConfiguration.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        Object actual = parametersField.get(config);

        assertSame("SSLConfiguration#setParameters should store the supplied SSLParametersConfiguration",
                mockParams, actual);
    }
}
