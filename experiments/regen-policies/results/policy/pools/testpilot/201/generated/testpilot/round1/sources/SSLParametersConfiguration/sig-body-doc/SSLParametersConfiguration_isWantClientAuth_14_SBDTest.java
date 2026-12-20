package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isWantClientAuth_14_SBDTest {

    @Test
    public void testIsWantClientAuth() {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default the wantClientAuth flag should be null (unspecified)
        assertNull("Default wantClientAuth should be null", config.isWantClientAuth());

        // Set the flag to true using the public setter (String based, as per Logback conventions)
        config.setWantClientAuth("true");
        assertEquals("wantClientAuth should be TRUE after setting \"true\"",
                Boolean.TRUE, config.isWantClientAuth());

        // Set the flag to false and verify the change
        config.setWantClientAuth("false");
        assertEquals("wantClientAuth should be FALSE after setting \"false\"",
                Boolean.FALSE, config.isWantClientAuth());
    }
}
