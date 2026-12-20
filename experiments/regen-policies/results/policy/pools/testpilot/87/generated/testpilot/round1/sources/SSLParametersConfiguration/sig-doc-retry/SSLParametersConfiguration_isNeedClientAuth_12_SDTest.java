package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isNeedClientAuth_12_SDTest {

    @Test
    public void testIsNeedClientAuth() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // default value should be null (not set)
        assertNull("Default needClientAuth should be null", cfg.isNeedClientAuth());

        // set to true and verify
        cfg.setNeedClientAuth(Boolean.TRUE);
        assertEquals("needClientAuth should be Boolean.TRUE after setting Boolean.TRUE",
                Boolean.TRUE, cfg.isNeedClientAuth());

        // set to false and verify
        cfg.setNeedClientAuth(Boolean.FALSE);
        assertEquals("needClientAuth should be Boolean.FALSE after setting Boolean.FALSE",
                Boolean.FALSE, cfg.isNeedClientAuth());

        // clear the setting by passing null and verify it becomes null again
        cfg.setNeedClientAuth(null);
        assertNull("needClientAuth should be null after setting null", cfg.isNeedClientAuth());
    }
}
