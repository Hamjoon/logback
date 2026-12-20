package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLConfiguration#setParameters(SSLParametersConfiguration)}.
 */
public class SSLConfiguration_setParameters_2_SBDTest {

    @Test
    public void testSetParameters() {
        // Arrange: create a fresh SSLConfiguration instance and a mock SSLParametersConfiguration
        SSLConfiguration config = new SSLConfiguration();
        SSLParametersConfiguration mockParams = Mockito.mock(SSLParametersConfiguration.class);

        // Act: set the parameters on the configuration
        config.setParameters(mockParams);

        // Assert: the internal field should now reference the mock we passed in.
        // SSLConfiguration provides a getter for the parameters; if it does not,
        // we fall back to reflection to verify the private field.
        SSLParametersConfiguration retrieved;
        try {
            // Prefer the public getter if it exists
            retrieved = config.getParameters();
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Use reflection as a safety‑net
            java.lang.reflect.Field field = SSLConfiguration.class.getDeclaredField("parameters");
            field.setAccessible(true);
            retrieved = (SSLParametersConfiguration) field.get(config);
        }

        // Verify that the retrieved instance is exactly the one we set
        assertThat("The parameters set should be returned by getParameters()", retrieved, sameInstance(mockParams));
    }
}
