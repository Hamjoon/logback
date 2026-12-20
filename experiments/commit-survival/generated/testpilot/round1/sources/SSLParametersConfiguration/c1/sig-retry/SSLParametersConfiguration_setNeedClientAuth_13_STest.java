package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setNeedClientAuth_13_STest {

    /**
     * Retrieves the value of the private {@code needClientAuth} field from an
     * {@link SSLParametersConfiguration} instance using reflection.
     *
     * @param config the configuration instance
     * @return the current value of {@code needClientAuth} (may be {@code null})
     * @throws Exception if the field cannot be accessed
     */
    private static Boolean getNeedClientAuthViaReflection(SSLParametersConfiguration config) throws Exception {
        Field field = SSLParametersConfiguration.class.getDeclaredField("needClientAuth");
        field.setAccessible(true);
        return (Boolean) field.get(config);
    }

    @Test
    public void testSetNeedClientAuth() throws Exception {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Initially the value should be null
        assertNull("Initial needClientAuth should be null", getNeedClientAuthViaReflection(config));

        // Set to true and verify
        config.setNeedClientAuth(Boolean.TRUE);
        assertEquals("needClientAuth should be TRUE after setting TRUE",
                Boolean.TRUE, getNeedClientAuthViaReflection(config));

        // Set to false and verify
        config.setNeedClientAuth(Boolean.FALSE);
        assertEquals("needClientAuth should be FALSE after setting FALSE",
                Boolean.FALSE, getNeedClientAuthViaReflection(config));

        // Set to null and verify it resets to null
        config.setNeedClientAuth(null);
        assertNull("needClientAuth should be null after setting null",
                getNeedClientAuthViaReflection(config));
    }
}
