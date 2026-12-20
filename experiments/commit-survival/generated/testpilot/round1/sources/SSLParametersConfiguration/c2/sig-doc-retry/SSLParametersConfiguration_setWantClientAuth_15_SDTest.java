package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SSLParametersConfiguration_setWantClientAuth_15_SDTest {

    /**
     * Utility that reads the private {@code wantClientAuth} field from an
     * {@link SSLParametersConfiguration} instance via reflection.
     *
     * @param config the configuration instance
     * @return the current value of the {@code wantClientAuth} field (may be {@code null})
     * @throws RuntimeException if the reflective access fails
     */
    private static Boolean getWantClientAuthViaReflection(SSLParametersConfiguration config) {
        try {
            Field field = SSLParametersConfiguration.class.getDeclaredField("wantClientAuth");
            field.setAccessible(true);
            return (Boolean) field.get(config);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to access wantClientAuth field", e);
        }
    }

    @Test
    public void testSetWantClientAuth() {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Initially the flag should be null (unspecified)
        assertNull("Initial wantClientAuth should be null", getWantClientAuthViaReflection(config));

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
