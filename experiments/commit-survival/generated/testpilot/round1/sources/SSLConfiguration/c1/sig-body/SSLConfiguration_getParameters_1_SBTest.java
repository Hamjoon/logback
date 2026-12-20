package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLConfiguration_getParameters_1_SBTest {

    @Test
    public void testGetParameters() {
        // Arrange: create a fresh SSLConfiguration instance
        SSLConfiguration config = new SSLConfiguration();

        // Act: retrieve the parameters twice
        SSLParametersConfiguration firstCall = config.getParameters();
        SSLParametersConfiguration secondCall = config.getParameters();

        // Assert: the returned object is not null
        assertNotNull("First call to getParameters() should not return null", firstCall);

        // Assert: both calls return the same instance (caching behavior)
        assertSame("Subsequent calls should return the same SSLParametersConfiguration instance",
                firstCall, secondCall);

        // Assert: the instance is of the expected type
        assertTrue("Returned object should be an instance of SSLParametersConfiguration",
                firstCall instanceof SSLParametersConfiguration);
    }
}
