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
        // Arrange: create a fresh configuration instance
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // Act & Assert: set to true and verify the private field is updated
        cfg.setNeedClientAuth(Boolean.TRUE);
        Field needField = SSLParametersConfiguration.class.getDeclaredField("needClientAuth");
        needField.setAccessible(true);
        Object value = needField.get(cfg);
        assertEquals("needClientAuth should be TRUE after setting TRUE", Boolean.TRUE, value);

        // Act & Assert: set to false and verify the private field is updated
        cfg.setNeedClientAuth(Boolean.FALSE);
        value = needField.get(cfg);
        assertEquals("needClientAuth should be FALSE after setting FALSE", Boolean.FALSE, value);

        // Act & Assert: set to null and verify the private field becomes null
        cfg.setNeedClientAuth(null);
        value = needField.get(cfg);
        assertNull("needClientAuth should be null after setting null", value);
    }
}
