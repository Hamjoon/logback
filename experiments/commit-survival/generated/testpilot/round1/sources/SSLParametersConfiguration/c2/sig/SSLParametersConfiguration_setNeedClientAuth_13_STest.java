package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_setNeedClientAuth_13_STest {

    @Test
    public void testSetNeedClientAuth() {
        // Create a fresh configuration instance
        SSLParametersConfiguration config = new SSLParametersConfiguration();

        // By default the needClientAuth flag should be null (unspecified)
        assertNull("Default needClientAuth should be null", config.getNeedClientAuth());

        // Set the flag to true and verify the getter reflects the change
        config.setNeedClientAuth(Boolean.TRUE);
        assertEquals("needClientAuth should be TRUE after setting TRUE", Boolean.TRUE, config.getNeedClientAuth());

        // Set the flag to false and verify the getter reflects the change
        config.setNeedClientAuth(Boolean.FALSE);
        assertEquals("needClientAuth should be FALSE after setting FALSE", Boolean.FALSE, config.getNeedClientAuth());

        // Reset the flag to null and verify the getter returns null again
        config.setNeedClientAuth(null);
        assertNull("needClientAuth should be null after resetting to null", config.getNeedClientAuth());
    }
}
