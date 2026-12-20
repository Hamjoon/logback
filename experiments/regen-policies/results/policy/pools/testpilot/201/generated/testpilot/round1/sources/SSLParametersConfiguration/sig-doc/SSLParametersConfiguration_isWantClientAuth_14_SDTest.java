package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isWantClientAuth_14_SDTest {

    @Test
    public void testIsWantClientAuth() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. Default value should be null (no explicit configuration)
        assertNull("Default wantClientAuth should be null", config.isWantClientAuth());

        // 2. Setting to \"true\" should make the method return Boolean.TRUE
        config.setWantClientAuth("true");
        assertEquals("Setting wantClientAuth to \"true\" should return Boolean.TRUE",
                Boolean.TRUE, config.isWantClientAuth());

        // 3. Setting to \"false\" should make the method return Boolean.FALSE
        config.setWantClientAuth("false");
        assertEquals("Setting wantClientAuth to \"false\" should return Boolean.FALSE",
                Boolean.FALSE, config.isWantClientAuth());

        // 4. The setter should be case‑insensitive
        config.setWantClientAuth("TrUe");
        assertEquals("Case‑insensitive value \"TrUe\" should be interpreted as Boolean.TRUE",
                Boolean.TRUE, config.isWantClientAuth());

        // 5. An unrecognised value should result in a null flag
        config.setWantClientAuth("invalid");
        assertNull("Unrecognised value should reset wantClientAuth to null", config.isWantClientAuth());
    }
}
