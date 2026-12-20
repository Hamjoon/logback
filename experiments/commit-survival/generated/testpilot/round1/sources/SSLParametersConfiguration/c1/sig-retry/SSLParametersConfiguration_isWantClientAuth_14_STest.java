package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isWantClientAuth_14_STest {

    @Test
    public void testIsWantClientAuth() {
        // Create a fresh configuration instance
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // 1. The default value must be null (i.e. not set)
        assertNull("Default wantClientAuth should be null", cfg.isWantClientAuth());

        // 2. Set the flag to true using the Boolean setter and verify
        cfg.setWantClientAuth(Boolean.TRUE);
        assertEquals("wantClientAuth should be Boolean.TRUE after setting true",
                Boolean.TRUE, cfg.isWantClientAuth());

        // 3. Set the flag to false using the Boolean setter and verify
        cfg.setWantClientAuth(Boolean.FALSE);
        assertEquals("wantClientAuth should be Boolean.FALSE after setting false",
                Boolean.FALSE, cfg.isWantClientAuth());

        // 4. Reset the flag to null and verify that the getter returns null again
        cfg.setWantClientAuth(null);
        assertNull("wantClientAuth should be null after resetting to null", cfg.isWantClientAuth());
    }
}
