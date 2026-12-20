package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SSLParametersConfiguration_isNeedClientAuth_12_SDTest {

    @Test
    public void testIsNeedClientAuth() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // default value should be null (not set)
        assertNull("Default needClientAuth should be null", cfg.isNeedClientAuth());

        // set to true (case‑insensitive) and verify
        cfg.setNeedClientAuth("true");
        assertEquals("needClientAuth should be Boolean.TRUE after setting \"true\"",
                Boolean.TRUE, cfg.isNeedClientAuth());

        // set to false (case‑insensitive) and verify
        cfg.setNeedClientAuth("false");
        assertEquals("needClientAuth should be Boolean.FALSE after setting \"false\"",
                Boolean.FALSE, cfg.isNeedClientAuth());

        // set using mixed case to ensure parsing is case‑insensitive
        cfg.setNeedClientAuth("TrUe");
        assertEquals("needClientAuth should be Boolean.TRUE after setting \"TrUe\"",
                Boolean.TRUE, cfg.isNeedClientAuth());

        // clear the setting by passing null and verify it becomes null again
        cfg.setNeedClientAuth(null);
        assertNull("needClientAuth should be null after setting null", cfg.isNeedClientAuth());
    }
}
