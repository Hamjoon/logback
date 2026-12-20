package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SSLParametersConfiguration#setWantClientAuth(Boolean)}.
 * <p>
 * The original test relied on {@code getWantClientAuth()} and {@code applyTo(SSLParameters)},
 * which are not present in the current version of {@code SSLParametersConfiguration}.
 * This test uses reflection to verify that the setter correctly updates the internal
 * {@code wantClientAuth} field.
 */
public class SSLParametersConfiguration_setWantClientAuth_15_SBDTest {

    /**
     * Helper that reads a private field value via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }

    @Test
    public void testSetWantClientAuth() throws Exception {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. Set to true and verify the internal field
        config.setWantClientAuth(Boolean.TRUE);
        assertEquals("Internal field wantClientAuth should be Boolean.TRUE after setting true",
                Boolean.TRUE, getPrivateField(config, "wantClientAuth"));

        // 2. Set to false and verify the internal field
        config.setWantClientAuth(Boolean.FALSE);
        assertEquals("Internal field wantClientAuth should be Boolean.FALSE after setting false",
                Boolean.FALSE, getPrivateField(config, "wantClientAuth"));

        // 3. Set to null and verify the internal field becomes null
        config.setWantClientAuth(null);
        assertNull("Internal field wantClientAuth should be null after setting null",
                getPrivateField(config, "wantClientAuth"));
    }
}
