package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SSLConfiguration#getParameters()}.
 */
public class SSLConfiguration_getParameters_1_SBTest {

    @Test
    public void testGetParameters() {
        // Arrange: create a fresh SSLConfiguration instance
        SSLConfiguration config = new SSLConfiguration();

        // Act: retrieve the parameters for the first time
        SSLConfiguration.SSLParametersConfiguration firstCall = config.getParameters();

        // Assert: the returned object is not null and of the expected type
        assertNotNull("First call to getParameters() should not return null", firstCall);
        assertThat(firstCall, Matchers.instanceOf(SSLConfiguration.SSLParametersConfiguration.class));

        // Act: retrieve the parameters a second time
        SSLConfiguration.SSLParametersConfiguration secondCall = config.getParameters();

        // Assert: the same instance should be returned (caching behavior)
        assertSame("Subsequent calls to getParameters() should return the same instance",
                firstCall, secondCall);
    }
}
