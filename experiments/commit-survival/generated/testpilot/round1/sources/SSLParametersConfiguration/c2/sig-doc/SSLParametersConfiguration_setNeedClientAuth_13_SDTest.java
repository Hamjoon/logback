package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLParametersConfiguration#setNeedClientAuth(Boolean)}.
 */
public class SSLParametersConfiguration_setNeedClientAuth_13_SDTest {

    @Test
    public void testSetNeedClientAuth() throws Exception {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Use reflection to access the private field that stores the value.
        Field needClientAuthField = SSLParametersConfiguration.class.getDeclaredField("needClientAuth");
        needClientAuthField.setAccessible(true);

        // 1. Set to Boolean.TRUE and verify.
        config.setNeedClientAuth(Boolean.TRUE);
        assertEquals("needClientAuth should be TRUE after setting TRUE",
                Boolean.TRUE, needClientAuthField.get(config));

        // 2. Set to Boolean.FALSE and verify.
        config.setNeedClientAuth(Boolean.FALSE);
        assertEquals("needClientAuth should be FALSE after setting FALSE",
                Boolean.FALSE, needClientAuthField.get(config));

        // 3. Set to null and verify that the field is cleared.
        config.setNeedClientAuth(null);
        assertNull("needClientAuth should be null after setting null",
                needClientAuthField.get(config));
    }
}
