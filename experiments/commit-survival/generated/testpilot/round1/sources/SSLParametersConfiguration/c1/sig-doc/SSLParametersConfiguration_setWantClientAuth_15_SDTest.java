package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLParametersConfiguration#setWantClientAuth(Boolean)}.
 */
public class SSLParametersConfiguration_setWantClientAuth_15_SDTest {

    /**
     * Verifies that {@code setWantClientAuth} correctly stores the supplied value
     * (including {@code null}) in the private {@code wantClientAuth} field.
     */
    @Test
    public void testSetWantClientAuth() throws Exception {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // initially the field should be null
        assertNull(getPrivateField(config, "wantClientAuth"));

        // set to TRUE and verify
        config.setWantClientAuth(Boolean.TRUE);
        assertEquals(Boolean.TRUE, getPrivateField(config, "wantClientAuth"));

        // set to FALSE and verify
        config.setWantClientAuth(Boolean.FALSE);
        assertEquals(Boolean.FALSE, getPrivateField(config, "wantClientAuth"));

        // set to null and verify
        config.setWantClientAuth(null);
        assertNull(getPrivateField(config, "wantClientAuth"));
    }

    /**
     * Utility method that uses reflection to read a private field from the
     * {@link SSLParametersConfiguration} instance.
     *
     * @param target the instance to inspect
     * @param fieldName the name of the private field
     * @return the value of the field (may be {@code null})
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(SSLParametersConfiguration target, String fieldName) throws Exception {
        Field field = SSLParametersConfiguration.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
