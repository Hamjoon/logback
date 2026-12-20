package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link SSLParametersConfiguration#setWantClientAuth(Boolean)}.
 * The original test used a non‑existent {@code getWantClientAuth()} method.
 * This version obtains the value of the private {@code wantClientAuth} field
 * via reflection, which works for all Logback versions that contain the
 * {@code wantClientAuth} field.
 */
public class SSLParametersConfiguration_setWantClientAuth_15_STest {

    /**
     * Retrieves the current value of the private {@code wantClientAuth}
     * field from the given {@link SSLParametersConfiguration} instance.
     *
     * @param config the configuration instance
     * @return the {@link Boolean} value stored in the field, or {@code null}
     *         if the field is not set
     */
    private static Boolean getWantClientAuth(SSLParametersConfiguration config) {
        try {
            Field field = SSLParametersConfiguration.class.getDeclaredField("wantClientAuth");
            field.setAccessible(true);
            return (Boolean) field.get(config);
        } catch (NoSuchFieldException e) {
            // If the field does not exist, the test cannot proceed.
            throw new AssertionError("Field 'wantClientAuth' not found in SSLParametersConfiguration", e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access field 'wantClientAuth'", e);
        }
    }

    @Test
    public void testSetWantClientAuth() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // initial state should be null (unspecified)
        assertNull("Initial wantClientAuth should be null", getWantClientAuth(config));

        // set to true and verify
        config.setWantClientAuth(Boolean.TRUE);
        assertEquals("wantClientAuth should be TRUE after setting TRUE",
                Boolean.TRUE, getWantClientAuth(config));

        // set to false and verify
        config.setWantClientAuth(Boolean.FALSE);
        assertEquals("wantClientAuth should be FALSE after setting FALSE",
                Boolean.FALSE, getWantClientAuth(config));

        // reset to null and verify
        config.setWantClientAuth(null);
        assertNull("wantClientAuth should be null after resetting to null",
                getWantClientAuth(config));
    }
}
