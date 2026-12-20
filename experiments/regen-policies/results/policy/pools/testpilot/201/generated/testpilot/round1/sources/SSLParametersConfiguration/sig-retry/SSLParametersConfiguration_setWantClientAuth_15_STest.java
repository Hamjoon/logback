package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setWantClientAuth_15_STest {

    /**
     * Utility method that uses reflection to read the {@code wantClientAuth}
     * field from {@link SSLParametersConfiguration}. This is necessary because
     * the current version of the class does not expose a public getter for this
     * property.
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
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // initial state should be null (unspecified)
        assertNull("Initial wantClientAuth should be null", getWantClientAuthViaReflection(config));

        // set to true and verify
        config.setWantClientAuth(Boolean.TRUE);
        assertEquals("wantClientAuth should be TRUE after setting TRUE",
                Boolean.TRUE, getWantClientAuthViaReflection(config));

        // set to false and verify
        config.setWantClientAuth(Boolean.FALSE);
        assertEquals("wantClientAuth should be FALSE after setting FALSE",
                Boolean.FALSE, getWantClientAuthViaReflection(config));

        // set back to null and verify
        config.setWantClientAuth(null);
        assertNull("wantClientAuth should be null after setting null",
                getWantClientAuthViaReflection(config));
    }
}
