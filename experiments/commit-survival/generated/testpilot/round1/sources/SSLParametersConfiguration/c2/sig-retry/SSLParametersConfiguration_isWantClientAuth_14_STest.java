package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isWantClientAuth_14_STest {

    @Test
    public void testIsWantClientAuth() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // default value should be null (not set)
        assertNull("Default wantClientAuth should be null", config.isWantClientAuth());

        // set to true using the Boolean setter
        config.setWantClientAuth(Boolean.TRUE);
        assertEquals("wantClientAuth should be Boolean.TRUE after setting Boolean.TRUE",
                Boolean.TRUE, config.isWantClientAuth());

        // set to false using the Boolean setter
        config.setWantClientAuth(Boolean.FALSE);
        assertEquals("wantClientAuth should be Boolean.FALSE after setting Boolean.FALSE",
                Boolean.FALSE, config.isWantClientAuth());

        // reset to null (simulating an invalid or cleared value)
        config.setWantClientAuth(null);
        assertNull("wantClientAuth should be null after resetting to null",
                config.isWantClientAuth());
    }
}
