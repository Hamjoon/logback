package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setWantClientAuth_15_SBDTest {

    /**
     * Utility that uses reflection to read the private {@code wantClientAuth}
     * field from {@link SSLParametersConfiguration}. This avoids a direct
     * getter call (which does not exist in the version of Logback used in the
     * test harness) while still allowing us to verify that the setter works
     * correctly.
     */
    private static Boolean getWantClientAuthViaReflection(SSLParametersConfiguration config) {
        try {
            Field field = SSLParametersConfiguration.class.getDeclaredField("wantClientAuth");
            field.setAccessible(true);
            return (Boolean) field.get(config);
        } catch (NoSuchFieldException e) {
            throw new AssertionError("Field 'wantClientAuth' does not exist in SSLParametersConfiguration", e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access field 'wantClientAuth'", e);
        }
    }

    @Test
    public void testSetWantClientAuth() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // set to true and verify
        config.setWantClientAuth(Boolean.TRUE);
        assertEquals("wantClientAuth should be TRUE after setting TRUE",
                Boolean.TRUE, getWantClientAuthViaReflection(config));

        // set to false and verify
        config.setWantClientAuth(Boolean.FALSE);
        assertEquals("wantClientAuth should be FALSE after setting FALSE",
                Boolean.FALSE, getWantClientAuthViaReflection(config));

        // set to null and verify
        config.setWantClientAuth(null);
        assertNull("wantClientAuth should be null after setting null",
                getWantClientAuthViaReflection(config));
    }
}
