package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLParametersConfiguration#setNeedClientAuth(Boolean)}.
 */
public class SSLParametersConfiguration_setNeedClientAuth_13_STest {

    @Test
    public void testSetNeedClientAuth() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // set to true and verify the private field is updated
        cfg.setNeedClientAuth(Boolean.TRUE);
        Field needClientAuthField = SSLParametersConfiguration.class.getDeclaredField("needClientAuth");
        needClientAuthField.setAccessible(true);
        Object value = needClientAuthField.get(cfg);
        assertEquals("needClientAuth should be Boolean.TRUE after setting true", Boolean.TRUE, value);

        // set to false and verify
        cfg.setNeedClientAuth(Boolean.FALSE);
        value = needClientAuthField.get(cfg);
        assertEquals("needClientAuth should be Boolean.FALSE after setting false", Boolean.FALSE, value);

        // set to null and verify the field becomes null
        cfg.setNeedClientAuth(null);
        value = needClientAuthField.get(cfg);
        assertNull("needClientAuth should be null after setting null", value);
    }
}
