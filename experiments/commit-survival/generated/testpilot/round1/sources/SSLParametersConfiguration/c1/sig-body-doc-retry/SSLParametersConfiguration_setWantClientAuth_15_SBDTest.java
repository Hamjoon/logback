package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link SSLParametersConfiguration#setWantClientAuth(Boolean)}.
 * The original test used a non‑existent getter {@code getWantClientAuth()}.
 * This version accesses the private {@code wantClientAuth} field via reflection
 * to verify the behaviour of the setter.
 */
public class SSLParametersConfiguration_setWantClientAuth_15_SBDTest {

    /**
     * Retrieves the value of the private {@code wantClientAuth} field from the
     * given {@link SSLParametersConfiguration} instance using reflection.
     *
     * @param config the configuration instance
     * @return the current value of {@code wantClientAuth} (may be {@code null})
     * @throws Exception if reflection fails
     */
    private static Boolean getWantClientAuthViaReflection(SSLParametersConfiguration config) throws Exception {
        Field field = SSLParametersConfiguration.class.getDeclaredField("wantClientAuth");
        field.setAccessible(true);
        return (Boolean) field.get(config);
    }

    @Test
    public void testSetWantClientAuth() throws Exception {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Initial state should be null
        assertNull("Initial wantClientAuth should be null", getWantClientAuthViaReflection(config));

        // Set to true and verify
        config.setWantClientAuth(Boolean.TRUE);
        assertEquals("wantClientAuth should be TRUE after setting TRUE",
                Boolean.TRUE, getWantClientAuthViaReflection(config));

        // Set to false and verify
        config.setWantClientAuth(Boolean.FALSE);
        assertEquals("wantClientAuth should be FALSE after setting FALSE",
                Boolean.FALSE, getWantClientAuthViaReflection(config));

        // Set back to null and verify
        config.setWantClientAuth(null);
        assertNull("wantClientAuth should be null after setting null",
                getWantClientAuthViaReflection(config));
    }
}
