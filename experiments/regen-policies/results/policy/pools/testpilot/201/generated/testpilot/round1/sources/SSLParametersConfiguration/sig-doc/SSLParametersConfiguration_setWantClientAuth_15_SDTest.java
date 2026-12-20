package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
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

        // set to true and verify
        cfg.setWantClientAuth(Boolean.TRUE);
        // try to read via public getter if present
        try {
            Boolean got = cfg.getWantClientAuth();
            assertEquals("WantClientAuth should be TRUE after setting TRUE", Boolean.TRUE, got);
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // fallback to reflection if getter does not exist
            Field f = SSLParametersConfiguration.class.getDeclaredField("wantClientAuth");
            f.setAccessible(true);
            assertEquals("WantClientAuth field should be TRUE after setting TRUE", Boolean.TRUE, f.get(cfg));
        }

        // set to false and verify
        cfg.setWantClientAuth(Boolean.FALSE);
        try {
            Boolean got = cfg.getWantClientAuth();
            assertEquals("WantClientAuth should be FALSE after setting FALSE", Boolean.FALSE, got);
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            Field f = SSLParametersConfiguration.class.getDeclaredField("wantClientAuth");
            f.setAccessible(true);
            assertEquals("WantClientAuth field should be FALSE after setting FALSE", Boolean.FALSE, f.get(cfg));
        }

        // set to null and verify
        cfg.setWantClientAuth(null);
        try {
            Boolean got = cfg.getWantClientAuth();
            assertNull("WantClientAuth should be null after setting null", got);
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            Field f = SSLParametersConfiguration.class.getDeclaredField("wantClientAuth");
            f.setAccessible(true);
            assertNull("WantClientAuth field should be null after setting null", f.get(cfg));
        }
    }
}
