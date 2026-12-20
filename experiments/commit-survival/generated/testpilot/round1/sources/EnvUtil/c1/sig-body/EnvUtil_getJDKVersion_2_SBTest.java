package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_getJDKVersion_2_SBTest {

    @Test
    public void testGetJDKVersion() {
        // Standard Java 8 version string
        assertEquals("1.8.0_231 should be parsed as 8", 8, EnvUtil.getJDKVersion("1.8.0_231"));

        // Java 11 version string (post‑Java‑9 scheme)
        assertEquals("11.0.2 should be parsed as 11", 11, EnvUtil.getJDKVersion("11.0.2"));

        // Simple single‑digit version
        assertEquals("9 should be parsed as 9", 9, EnvUtil.getJDKVersion("9"));

        // Java 7 version string
        assertEquals("1.7 should be parsed as 7", 7, EnvUtil.getJDKVersion("1.7"));

        // Non‑numeric leading character – should yield 0
        assertEquals("invalid should be parsed as 0", 0, EnvUtil.getJDKVersion("invalid"));

        // Empty string – should yield 0
        assertEquals("empty string should be parsed as 0", 0, EnvUtil.getJDKVersion(""));

        // Version string with only the leading '1.' prefix – should yield 0 after the dot
        assertEquals("1. should be parsed as 0", 0, EnvUtil.getJDKVersion("1."));
    }
}
