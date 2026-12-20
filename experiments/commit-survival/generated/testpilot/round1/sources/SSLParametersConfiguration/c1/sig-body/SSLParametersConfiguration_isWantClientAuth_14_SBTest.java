package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isWantClientAuth_14_SBTest {

    @Test
    public void testIsWantClientAuth() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // Access the private field 'wantClientAuth' via reflection
        Field wantClientAuthField = SSLParametersConfiguration.class.getDeclaredField("wantClientAuth");
        wantClientAuthField.setAccessible(true);

        // Case 1: wantClientAuth = true
        wantClientAuthField.set(cfg, Boolean.TRUE);
        assertEquals("Expected isWantClientAuth() to return Boolean.TRUE", Boolean.TRUE, cfg.isWantClientAuth());

        // Case 2: wantClientAuth = false
        wantClientAuthField.set(cfg, Boolean.FALSE);
        assertEquals("Expected isWantClientAuth() to return Boolean.FALSE", Boolean.FALSE, cfg.isWantClientAuth());

        // Case 3: wantClientAuth = null (default / unspecified)
        wantClientAuthField.set(cfg, null);
        assertNull("Expected isWantClientAuth() to return null when not set", cfg.isWantClientAuth());
    }
}
