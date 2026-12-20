package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isNeedClientAuth_12_SDTest {

    @Test
    public void testIsNeedClientAuth() {
        // Create a fresh configuration instance
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // By default the flag should be null (i.e., not configured)
        assertNull("Default needClientAuth should be null", cfg.isNeedClientAuth());

        // Set the flag to true using the Boolean setter and verify
        cfg.setNeedClientAuth(Boolean.TRUE);
        assertEquals("needClientAuth should be TRUE after setting Boolean.TRUE",
                Boolean.TRUE, cfg.isNeedClientAuth());

        // Set the flag to false and verify
        cfg.setNeedClientAuth(Boolean.FALSE);
        assertEquals("needClientAuth should be FALSE after setting Boolean.FALSE",
                Boolean.FALSE, cfg.isNeedClientAuth());
    }
}
