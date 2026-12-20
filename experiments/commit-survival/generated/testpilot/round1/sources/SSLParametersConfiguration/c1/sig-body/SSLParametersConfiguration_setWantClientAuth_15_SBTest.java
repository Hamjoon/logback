package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLParametersConfiguration#setWantClientAuth(Boolean)}.
 */
public class SSLParametersConfiguration_setWantClientAuth_15_SBTest {

    @Test
    public void testSetWantClientAuth() throws Exception {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // set to true and verify
        config.setWantClientAuth(Boolean.TRUE);
        assertEquals(Boolean.TRUE, getWantClientAuth(config));

        // set to false and verify
        config.setWantClientAuth(Boolean.FALSE);
        assertEquals(Boolean.FALSE, getWantClientAuth(config));

        // set to null and verify
        config.setWantClientAuth(null);
        assertNull(getWantClientAuth(config));
    }

    /**
     * Uses reflection to read the private {@code wantClientAuth} field from
     * {@link SSLParametersConfiguration}.
     */
    private static Boolean getWantClientAuth(SSLParametersConfiguration config) throws Exception {
        Field field = SSLParametersConfiguration.class.getDeclaredField("wantClientAuth");
        field.setAccessible(true);
        return (Boolean) field.get(config);
    }
}
