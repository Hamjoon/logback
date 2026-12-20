package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class SSLParametersConfiguration_isNeedClientAuth_12_SBTest {

    @Test
    public void testIsNeedClientAuth() throws Exception {
        // Create a fresh configuration instance.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default the needClientAuth flag should be null.
        assertNull("Default needClientAuth should be null", config.isNeedClientAuth());

        // Access the private field directly to set known values.
        Field needClientAuthField = SSLParametersConfiguration.class.getDeclaredField("needClientAuth");
        needClientAuthField.setAccessible(true);

        // Set to Boolean.TRUE and verify the getter returns the same value.
        needClientAuthField.set(config, Boolean.TRUE);
        assertEquals("needClientAuth should be TRUE after setting", Boolean.TRUE, config.isNeedClientAuth());

        // Set to Boolean.FALSE and verify the getter returns the same value.
        needClientAuthField.set(config, Boolean.FALSE);
        assertEquals("needClientAuth should be FALSE after setting", Boolean.FALSE, config.isNeedClientAuth());
    }
}
