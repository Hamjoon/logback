package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SSLParametersConfiguration#setWantClientAuth(Boolean)}.
 */
public class SSLParametersConfiguration_setWantClientAuth_15_SDTest {

    @Test
    public void testSetWantClientAuth() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // Access the private field once (make it accessible for all checks)
        Field wantClientAuthField = SSLParametersConfiguration.class.getDeclaredField("wantClientAuth");
        wantClientAuthField.setAccessible(true);

        // set to true and verify
        cfg.setWantClientAuth(Boolean.TRUE);
        assertEquals("WantClientAuth should be TRUE after setting TRUE",
                Boolean.TRUE, wantClientAuthField.get(cfg));

        // set to false and verify
        cfg.setWantClientAuth(Boolean.FALSE);
        assertEquals("WantClientAuth should be FALSE after setting FALSE",
                Boolean.FALSE, wantClientAuthField.get(cfg));

        // set to null and verify
        cfg.setWantClientAuth(null);
        assertNull("WantClientAuth should be null after setting null",
                wantClientAuthField.get(cfg));
    }
}
