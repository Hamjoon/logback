package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLParametersConfiguration#isNeedClientAuth()}.
 */
public class SSLParametersConfiguration_isNeedClientAuth_12_SDTest {

    @Test
    public void testIsNeedClientAuth() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // By default the field should be null (no explicit configuration)
        assertNull("Default needClientAuth should be null", cfg.isNeedClientAuth());

        // Use reflection to manipulate the private field 'needClientAuth'
        Field needClientAuthField = SSLParametersConfiguration.class.getDeclaredField("needClientAuth");
        needClientAuthField.setAccessible(true);

        // Set to Boolean.TRUE and verify
        needClientAuthField.set(cfg, Boolean.TRUE);
        assertEquals("needClientAuth should be TRUE after setting", Boolean.TRUE, cfg.isNeedClientAuth());

        // Set to Boolean.FALSE and verify
        needClientAuthField.set(cfg, Boolean.FALSE);
        assertEquals("needClientAuth should be FALSE after setting", Boolean.FALSE, cfg.isNeedClientAuth());

        // Set back to null and verify
        needClientAuthField.set(cfg, null);
        assertNull("needClientAuth should be null after resetting", cfg.isNeedClientAuth());
    }
}
