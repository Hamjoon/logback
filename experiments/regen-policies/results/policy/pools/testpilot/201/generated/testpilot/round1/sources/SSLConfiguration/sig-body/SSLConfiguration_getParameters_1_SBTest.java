package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SSLConfiguration_getParameters_1_SBTest {

    @Test
    public void testGetParameters() {
        // Arrange: create a fresh SSLConfiguration instance
        SSLConfiguration config = new SSLConfiguration();

        // Act: retrieve the parameters for the first time
        SSLParametersConfiguration firstCall = config.getParameters();

        // Assert: the returned object should not be null and of the correct type
        assertNotNull("First call to getParameters() should not return null", firstCall);
        assertThat(firstCall, Matchers.instanceOf(SSLParametersConfiguration.class));

        // Act: retrieve the parameters a second time
        SSLParametersConfiguration secondCall = config.getParameters();

        // Assert: the same instance should be returned (lazy initialization)
        assertSame("Subsequent calls to getParameters() should return the same instance",
                firstCall, secondCall);
    }
}
