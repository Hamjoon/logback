package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@link SSLParametersConfiguration#setWantClientAuth(Boolean)} method.
 * Since {@code SSLParametersConfiguration} does not expose a public getter for the
 * {@code wantClientAuth} property, the test inspects the private field via reflection.
 */
public class SSLParametersConfiguration_setWantClientAuth_15_SDTest {

    /**
     * Retrieves the value of the private {@code wantClientAuth} field from the given
     * {@link SSLParametersConfiguration} instance.
     *
     * @param config the configuration instance
     * @return the current value of {@code wantClientAuth} (may be {@code null})
     * @throws ReflectiveOperationException if the field cannot be accessed
     */
    private static Boolean getWantClientAuthViaReflection(SSLParametersConfiguration config)
            throws ReflectiveOperationException {
        Field field = SSLParametersConfiguration.class.getDeclaredField("wantClientAuth");
        field.setAccessible(true);
        return (Boolean) field.get(config);
    }

    @Test
    public void testSetWantClientAuth() throws Exception {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Initially the wantClientAuth flag should be null (unspecified)
        assertNull("Initial wantClientAuth should be null",
                getWantClientAuthViaReflection(config));

        // Set to TRUE and verify
        config.setWantClientAuth(Boolean.TRUE);
        assertEquals("wantClientAuth should be TRUE after setting TRUE",
                Boolean.TRUE, getWantClientAuthViaReflection(config));

        // Set to FALSE and verify
        config.setWantClientAuth(Boolean.FALSE);
        assertEquals("wantClientAuth should be FALSE after setting FALSE",
                Boolean.FALSE, getWantClientAuthViaReflection(config));

        // Reset to null and verify
        config.setWantClientAuth(null);
        assertNull("wantClientAuth should be null after resetting to null",
                getWantClientAuthViaReflection(config));
    }
}
