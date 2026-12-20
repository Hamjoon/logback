package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SSLParametersConfiguration_setWantClientAuth_15_STest {

    @Test
    public void testSetWantClientAuth() throws Exception {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // initially the field should be null
        assertNull(getWantClientAuthField(config));

        // set to Boolean.TRUE and verify
        config.setWantClientAuth(Boolean.TRUE);
        assertEquals(Boolean.TRUE, getWantClientAuthField(config));

        // set to Boolean.FALSE and verify
        config.setWantClientAuth(Boolean.FALSE);
        assertEquals(Boolean.FALSE, getWantClientAuthField(config));

        // set to null and verify the field is cleared
        config.setWantClientAuth(null);
        assertNull(getWantClientAuthField(config));
    }

    /**
     * Uses reflection to read the private {@code wantClientAuth} field from
     * {@link SSLParametersConfiguration}. This avoids a dependency on a public
     * getter (which may not exist) and keeps the test focused on the setter's
     * effect.
     */
    private static Boolean getWantClientAuthField(SSLParametersConfiguration config) throws Exception {
        Field field = SSLParametersConfiguration.class.getDeclaredField("wantClientAuth");
        field.setAccessible(true);
        return (Boolean) field.get(config);
    }
}
