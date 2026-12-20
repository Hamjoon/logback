package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLParametersConfiguration#setWantClientAuth(Boolean)}.
 */
public class SSLParametersConfiguration_setWantClientAuth_15_SBDTest {

    @Test
    public void testSetWantClientAuth() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // set to true and verify the private field is updated
        cfg.setWantClientAuth(Boolean.TRUE);
        Field f = SSLParametersConfiguration.class.getDeclaredField("wantClientAuth");
        f.setAccessible(true);
        Object value = f.get(cfg);
        assertEquals("wantClientAuth should be TRUE after setting TRUE", Boolean.TRUE, value);

        // set to false and verify
        cfg.setWantClientAuth(Boolean.FALSE);
        value = f.get(cfg);
        assertEquals("wantClientAuth should be FALSE after setting FALSE", Boolean.FALSE, value);

        // set to null and verify
        cfg.setWantClientAuth(null);
        value = f.get(cfg);
        assertNull("wantClientAuth should be null after setting null", value);
    }
}
