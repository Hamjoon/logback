package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SSLParametersConfiguration_setWantClientAuth_15_SBTest {

    @Test
    public void testSetWantClientAuth() throws Exception {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // set to true and verify internal state
        config.setWantClientAuth(Boolean.TRUE);
        Field field = SSLParametersConfiguration.class.getDeclaredField("wantClientAuth");
        field.setAccessible(true);
        assertEquals(Boolean.TRUE, field.get(config));

        // set to false and verify internal state
        config.setWantClientAuth(Boolean.FALSE);
        assertEquals(Boolean.FALSE, field.get(config));

        // set to null and verify internal state
        config.setWantClientAuth(null);
        assertNull(field.get(config));
    }
}
