package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

public class SSLConfiguration_setParameters_2_SBTest {

    @Test
    public void testSetParameters() throws Exception {
        // Arrange: create a fresh SSLConfiguration and a mock SSLParametersConfiguration
        SSLConfiguration config = new SSLConfiguration();
        SSLParametersConfiguration mockParams = Mockito.mock(SSLParametersConfiguration.class);

        // Act: set the parameters on the configuration
        config.setParameters(mockParams);

        // Assert: the private field 'parameters' should now reference the mock instance
        Field parametersField = SSLConfiguration.class.getDeclaredField("parameters");
        parametersField.setAccessible(true);
        Object actual = parametersField.get(config);
        assertSame("The parameters field should be set to the provided instance", mockParams, actual);
    }
}
