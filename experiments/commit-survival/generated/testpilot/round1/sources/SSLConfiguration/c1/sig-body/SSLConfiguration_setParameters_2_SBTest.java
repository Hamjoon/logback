package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SSLConfiguration_setParameters_2_SBTest {

    @Test
    public void testSetParameters() {
        // Arrange: create a fresh SSLConfiguration and a mock SSLParametersConfiguration
        SSLConfiguration config = new SSLConfiguration();
        SSLParametersConfiguration mockParams = Mockito.mock(SSLParametersConfiguration.class);

        // Act: set the parameters on the configuration
        config.setParameters(mockParams);

        // Assert: the internal field should now reference the mock instance
        assertSame("SSLConfiguration should store the provided SSLParametersConfiguration",
                mockParams, config.getParameters());
    }
}
