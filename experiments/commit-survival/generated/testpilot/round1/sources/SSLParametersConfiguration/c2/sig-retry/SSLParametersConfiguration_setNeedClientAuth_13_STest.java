package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@code setNeedClientAuth} method of {@link SSLParametersConfiguration}.
 * The original class does not expose a public getter for the {@code needClientAuth}
 * property, so the test accesses the private field via reflection.
 */
public class SSLParametersConfiguration_setNeedClientAuth_13_STest {

    /**
     * Retrieves the value of the private {@code needClientAuth} field from the
     * given configuration instance using reflection.
     *
     * @param config the configuration instance
     * @return the current {@code needClientAuth} value (may be {@code null})
     * @throws Exception if reflection fails
     */
    private static Boolean getNeedClientAuthViaReflection(SSLParametersConfiguration config) throws Exception {
        Field field = SSLParametersConfiguration.class.getDeclaredField("needClientAuth");
        field.setAccessible(true);
        return (Boolean) field.get(config);
    }

    @Test
    public void testSetNeedClientAuth() throws Exception {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default the needClientAuth flag should be null (unspecified)
        assertNull("Default needClientAuth should be null", getNeedClientAuthViaReflection(config));

        // Set the flag to true and verify the internal field reflects the change
        config.setNeedClientAuth(Boolean.TRUE);
        assertEquals("needClientAuth should be TRUE after setting TRUE",
                Boolean.TRUE, getNeedClientAuthViaReflection(config));

        // Set the flag to false and verify the internal field reflects the change
        config.setNeedClientAuth(Boolean.FALSE);
        assertEquals("needClientAuth should be FALSE after setting FALSE",
                Boolean.FALSE, getNeedClientAuthViaReflection(config));

        // Reset the flag to null and verify the internal field returns null again
        config.setNeedClientAuth(null);
        assertNull("needClientAuth should be null after resetting to null",
                getNeedClientAuthViaReflection(config));
    }
}
