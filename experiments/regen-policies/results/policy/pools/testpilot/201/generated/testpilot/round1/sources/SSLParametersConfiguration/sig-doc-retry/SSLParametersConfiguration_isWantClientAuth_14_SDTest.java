package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isWantClientAuth_14_SDTest {

    @Test
    public void testIsWantClientAuth() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // 1. Default value should be null (no explicit configuration)
        assertNull("Default wantClientAuth should be null", config.isWantClientAuth());

        // 2. Setting to Boolean.TRUE should make the method return Boolean.TRUE
        config.setWantClientAuth(Boolean.TRUE);
        assertEquals("Setting wantClientAuth to Boolean.TRUE should return Boolean.TRUE",
                Boolean.TRUE, config.isWantClientAuth());

        // 3. Setting to Boolean.FALSE should make the method return Boolean.FALSE
        config.setWantClientAuth(Boolean.FALSE);
        assertEquals("Setting wantClientAuth to Boolean.FALSE should return Boolean.FALSE",
                Boolean.FALSE, config.isWantClientAuth());

        // 4. Setting to null should reset the flag to null
        config.setWantClientAuth(null);
        assertNull("Setting wantClientAuth to null should reset it to null", config.isWantClientAuth());
    }
}
