package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLConfiguration#setParameters(SSLParametersConfiguration)}.
 */
public class SSLConfiguration_setParameters_2_SBDTest {

    @Test
    public void testSetParameters() throws Exception {
        // Arrange: create a configuration instance and a dummy parameters object
        SSLConfiguration config = new SSLConfiguration();
        SSLParametersConfiguration params = new SSLParametersConfiguration();

        // Act: set the parameters
        config.setParameters(params);

        // Assert: the private field "parameters" must now reference the same object
        Field f = SSLConfiguration.class.getDeclaredField("parameters");
        f.setAccessible(true);
        Object actual = f.get(config);
        assertSame("The parameters field should reference the object passed to setParameters", params, actual);

        // Act again: set the parameters to null
        config.setParameters(null);

        // Assert: the field should now be null
        actual = f.get(config);
        assertNull("The parameters field should be null after setting null", actual);
    }
}
