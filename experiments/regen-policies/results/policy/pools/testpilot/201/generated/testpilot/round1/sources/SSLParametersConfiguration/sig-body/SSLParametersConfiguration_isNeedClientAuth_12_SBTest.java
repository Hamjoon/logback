package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SSLParametersConfiguration_isNeedClientAuth_12_SBTest {

    @Test
    public void testIsNeedClientAuth() throws Exception {
        // Create a fresh configuration instance.
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default the needClientAuth flag should be null (unset).
        assertNull("Default needClientAuth should be null", config.isNeedClientAuth());

        // Use reflection to manipulate the private Boolean field 'needClientAuth'.
        Field needClientAuthField = SSLParametersConfiguration.class.getDeclaredField("needClientAuth");
        needClientAuthField.setAccessible(true);

        // Set the flag to Boolean.TRUE and verify the getter returns the same value.
        needClientAuthField.set(config, Boolean.TRUE);
        assertEquals("needClientAuth should be TRUE after setting it via reflection",
                Boolean.TRUE, config.isNeedClientAuth());

        // Set the flag to Boolean.FALSE and verify the getter returns the same value.
        needClientAuthField.set(config, Boolean.FALSE);
        assertEquals("needClientAuth should be FALSE after setting it via reflection",
                Boolean.FALSE, config.isNeedClientAuth());
    }
}
