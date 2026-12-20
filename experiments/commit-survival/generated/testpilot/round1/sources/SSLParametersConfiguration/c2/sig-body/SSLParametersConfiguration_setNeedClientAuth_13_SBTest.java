package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SSLParametersConfiguration_setNeedClientAuth_13_SBTest {

    @Test
    public void testSetNeedClientAuth() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // set to true and verify
        cfg.setNeedClientAuth(Boolean.TRUE);
        Field f = SSLParametersConfiguration.class.getDeclaredField("needClientAuth");
        f.setAccessible(true);
        Object value = f.get(cfg);
        assertEquals("needClientAuth should be TRUE after setting TRUE", Boolean.TRUE, value);

        // set to false and verify
        cfg.setNeedClientAuth(Boolean.FALSE);
        value = f.get(cfg);
        assertEquals("needClientAuth should be FALSE after setting FALSE", Boolean.FALSE, value);

        // set to null and verify
        cfg.setNeedClientAuth(null);
        value = f.get(cfg);
        assertNull("needClientAuth should be null after setting null", value);
    }
}
