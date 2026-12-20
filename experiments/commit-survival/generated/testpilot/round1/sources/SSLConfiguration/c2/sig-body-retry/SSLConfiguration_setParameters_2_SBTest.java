package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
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

        // Assert: try to read the value via a public getter if it exists,
        // otherwise fall back to inspecting the private field directly.
        Method getter = null;
        try {
            getter = SSLConfiguration.class.getMethod("getParameters");
        } catch (NoSuchMethodException ignored) {
            // No public getter – we will use reflection on the field.
        }

        if (getter != null) {
            // Getter is present; invoke it and verify the returned instance.
            SSLParametersConfiguration retrieved = (SSLParametersConfiguration) getter.invoke(config);
            assertSame("Getter should return the same instance passed to setParameters",
                    mockParams, retrieved);
        } else {
            // No getter; inspect the private field directly.
            Field field = SSLConfiguration.class.getDeclaredField("parameters");
            field.setAccessible(true);
            Object fieldValue = field.get(config);
            assertSame("Private field 'parameters' should reference the mock object",
                    mockParams, fieldValue);
        }
    }
}
