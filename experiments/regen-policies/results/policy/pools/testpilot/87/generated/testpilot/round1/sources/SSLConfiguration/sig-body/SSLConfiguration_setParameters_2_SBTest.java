package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLConfiguration#setParameters(SSLParametersConfiguration)}.
 */
public class SSLConfiguration_setParameters_2_SBTest {

    @Test
    public void testSetParameters() {
        // Arrange: create the object under test and a mock parameter object
        SSLConfiguration config = new SSLConfiguration();
        SSLParametersConfiguration mockParams = Mockito.mock(SSLParametersConfiguration.class);

        // Act: set the parameters
        config.setParameters(mockParams);

        // Assert: the internal field should now reference the mock we passed
        assertSame("The parameters field should reference the object passed to setParameters",
                mockParams, config.getParameters());

        // Act: set the parameters to null
        config.setParameters(null);

        // Assert: the internal field should now be null
        assertNull("The parameters field should be null after setting null", config.getParameters());
    }
}
