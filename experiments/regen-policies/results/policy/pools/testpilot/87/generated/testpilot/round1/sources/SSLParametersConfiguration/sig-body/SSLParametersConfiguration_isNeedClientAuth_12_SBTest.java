package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SSLParametersConfiguration_isNeedClientAuth_12_SBTest {

    @Test
    public void testIsNeedClientAuth() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // Access the private field 'needClientAuth' via reflection
        Field needClientAuthField = SSLParametersConfiguration.class.getDeclaredField("needClientAuth");
        needClientAuthField.setAccessible(true);

        // 1. Default value (should be null)
        assertNull("Default needClientAuth should be null", cfg.isNeedClientAuth());

        // 2. Set to Boolean.TRUE
        needClientAuthField.set(cfg, Boolean.TRUE);
        assertEquals("needClientAuth should be true after setting TRUE", Boolean.TRUE, cfg.isNeedClientAuth());

        // 3. Set to Boolean.FALSE
        needClientAuthField.set(cfg, Boolean.FALSE);
        assertEquals("needClientAuth should be false after setting FALSE", Boolean.FALSE, cfg.isNeedClientAuth());

        // 4. Reset to null
        needClientAuthField.set(cfg, null);
        assertNull("needClientAuth should be null after resetting to null", cfg.isNeedClientAuth());
    }
}
