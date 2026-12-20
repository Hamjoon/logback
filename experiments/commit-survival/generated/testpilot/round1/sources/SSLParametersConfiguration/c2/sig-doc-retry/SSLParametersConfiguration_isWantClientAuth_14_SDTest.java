package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isWantClientAuth_14_SDTest {

    @Test
    public void testIsWantClientAuth() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. Default value – should be null (no preference set)
        assertNull("Default wantClientAuth should be null", config.isWantClientAuth());

        // 2. Explicitly request client authentication (true)
        config.setWantClientAuth(Boolean.TRUE);
        assertEquals("When set to Boolean.TRUE the method should return Boolean.TRUE",
                     Boolean.TRUE, config.isWantClientAuth());

        // 3. Explicitly do NOT request client authentication (false)
        config.setWantClientAuth(Boolean.FALSE);
        assertEquals("When set to Boolean.FALSE the method should return Boolean.FALSE",
                     Boolean.FALSE, config.isWantClientAuth());

        // 4. Reset to no preference (null)
        config.setWantClientAuth(null);
        assertNull("After resetting to null the method should return null again",
                   config.isWantClientAuth());
    }
}
