package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setNeedClientAuth_13_SBDTest {

    @Test
    public void testSetNeedClientAuth() throws Exception {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // Access the private field to verify the effect of the setter
        Field needClientAuthField = SSLParametersConfiguration.class.getDeclaredField("needClientAuth");
        needClientAuthField.setAccessible(true);

        // 1. Set to Boolean.TRUE and verify
        config.setNeedClientAuth(Boolean.TRUE);
        assertEquals(Boolean.TRUE, needClientAuthField.get(config));

        // 2. Set to Boolean.FALSE and verify
        config.setNeedClientAuth(Boolean.FALSE);
        assertEquals(Boolean.FALSE, needClientAuthField.get(config));

        // 3. Set to null and verify
        config.setNeedClientAuth(null);
        assertNull(needClientAuthField.get(config));
    }
}
