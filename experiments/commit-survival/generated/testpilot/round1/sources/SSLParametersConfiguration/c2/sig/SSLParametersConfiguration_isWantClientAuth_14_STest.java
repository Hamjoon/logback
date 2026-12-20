package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isWantClientAuth_14_STest {

    @Test
    public void testIsWantClientAuth() {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // default value should be null (not set)
        assertNull("Default wantClientAuth should be null", config.isWantClientAuth());

        // set to true using the String setter
        config.setWantClientAuth("true");
        assertEquals("wantClientAuth should be Boolean.TRUE after setting \"true\"",
                Boolean.TRUE, config.isWantClientAuth());

        // set to false using the String setter
        config.setWantClientAuth("false");
        assertEquals("wantClientAuth should be Boolean.FALSE after setting \"false\"",
                Boolean.FALSE, config.isWantClientAuth());

        // set an invalid value – the underlying OptionHelper returns null
        config.setWantClientAuth("invalid-value");
        assertNull("wantClientAuth should be null after setting an invalid value",
                config.isWantClientAuth());
    }
}
