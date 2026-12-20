package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class SSLParametersConfiguration_isWantClientAuth_14_SBDTest {

    @Test
    public void testIsWantClientAuth() throws Exception {
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default the flag should be null (no preference set)
        assertNull("Default wantClientAuth should be null", config.isWantClientAuth());

        // Use reflection to set the private field to true and verify the getter
        Field wantClientAuthField = SSLParametersConfiguration.class.getDeclaredField("wantClientAuth");
        wantClientAuthField.setAccessible(true);
        wantClientAuthField.set(config, Boolean.TRUE);
        assertEquals("wantClientAuth should be TRUE after reflective set", Boolean.TRUE, config.isWantClientAuth());

        // Set the field to false and verify again
        wantClientAuthField.set(config, Boolean.FALSE);
        assertEquals("wantClientAuth should be FALSE after reflective set", Boolean.FALSE, config.isWantClientAuth());
    }
}
