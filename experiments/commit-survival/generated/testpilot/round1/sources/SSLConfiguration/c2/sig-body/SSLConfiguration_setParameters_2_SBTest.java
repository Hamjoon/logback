package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLConfiguration#setParameters(SSLParametersConfiguration)}.
 */
public class SSLConfiguration_setParameters_2_SBTest {

    @Test
    public void testSetParameters() throws Exception {
        // Arrange: create the object under test and a mock parameter object
        SSLConfiguration config = new SSLConfiguration();
        SSLParametersConfiguration mockParams = Mockito.mock(SSLParametersConfiguration.class);

        // Act: set the parameters
        config.setParameters(mockParams);

        // Assert: the internal 'parameters' field should now reference the mock object.
        // Prefer a public getter if it exists; otherwise fall back to reflection.
        try {
            // Try to use a public getter (present in recent Logback versions)
            SSLParametersConfiguration retrieved = config.getParameters();
            assertSame("Getter should return the same instance passed to setParameters", mockParams, retrieved);
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // No public getter – inspect the private field directly
            Field field = SSLConfiguration.class.getDeclaredField("parameters");
            field.setAccessible(true);
            Object fieldValue = field.get(config);
            assertSame("Private field 'parameters' should reference the mock object", mockParams, fieldValue);
        }
    }
}
