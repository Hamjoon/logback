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
        // Arrange
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Act – set to true
        config.setNeedClientAuth(Boolean.TRUE);

        // Assert – the private field needClientAuth should now be Boolean.TRUE
        Field needClientAuthField = SSLParametersConfiguration.class.getDeclaredField("needClientAuth");
        needClientAuthField.setAccessible(true);
        Object value = needClientAuthField.get(config);
        assertEquals("needClientAuth should be TRUE after setting TRUE", Boolean.TRUE, value);

        // Act – set to null
        config.setNeedClientAuth(null);

        // Assert – the field should now be null
        value = needClientAuthField.get(config);
        assertNull("needClientAuth should be null after setting null", value);
    }
}
