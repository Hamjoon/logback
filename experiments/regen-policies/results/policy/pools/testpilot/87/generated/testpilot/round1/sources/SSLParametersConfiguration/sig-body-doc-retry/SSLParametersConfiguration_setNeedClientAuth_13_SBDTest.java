package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setNeedClientAuth_13_SBDTest {

    /**
     * Retrieves the value of the private {@code needClientAuth} field from an
     * {@link SSLParametersConfiguration} instance via reflection.
     *
     * @param config the configuration instance
     * @return the current {@code needClientAuth} value (may be {@code null})
     * @throws RuntimeException if the reflective access fails
     */
    private static Boolean getNeedClientAuthReflectively(SSLParametersConfiguration config) {
        try {
            Field field = SSLParametersConfiguration.class.getDeclaredField("needClientAuth");
            field.setAccessible(true);
            return (Boolean) field.get(config);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to access needClientAuth field", e);
        }
    }

    @Test
    public void testSetNeedClientAuth() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // initial state should be null (unspecified)
        assertNull("Initial needClientAuth should be null", getNeedClientAuthReflectively(config));

        // set to true and verify
        config.setNeedClientAuth(Boolean.TRUE);
        assertEquals("needClientAuth should be TRUE after setting TRUE",
                Boolean.TRUE, getNeedClientAuthReflectively(config));

        // set to false and verify
        config.setNeedClientAuth(Boolean.FALSE);
        assertEquals("needClientAuth should be FALSE after setting FALSE",
                Boolean.FALSE, getNeedClientAuthReflectively(config));

        // set back to null and verify
        config.setNeedClientAuth(null);
        assertNull("needClientAuth should be null after setting null",
                getNeedClientAuthReflectively(config));
    }
}
