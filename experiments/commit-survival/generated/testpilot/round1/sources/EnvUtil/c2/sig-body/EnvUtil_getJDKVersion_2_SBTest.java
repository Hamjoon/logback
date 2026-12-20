package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_getJDKVersion_2_SBTest {

    @Test
    public void testGetJDKVersion() {
        // Standard Java 8 version string
        assertEquals("Java 8 version string should yield 8", 8,
                EnvUtil.getJDKVersion("1.8.0_231"));

        // Java 11 version string (post‑Java‑9 scheme)
        assertEquals("Java 11 version string should yield 11", 11,
                EnvUtil.getJDKVersion("11.0.2"));

        // Simple single‑digit version
        assertEquals("Single‑digit version should be parsed as is", 9,
                EnvUtil.getJDKVersion("9"));

        // Java 7 legacy format
        assertEquals("Java 7 legacy version string should yield 7", 7,
                EnvUtil.getJDKVersion("1.7.0_80"));

        // Non‑numeric leading characters should result in 0
        assertEquals("Non‑numeric start should return 0", 0,
                EnvUtil.getJDKVersion("invalid-version"));

        // Empty string should also return 0
        assertEquals("Empty string should return 0", 0,
                EnvUtil.getJDKVersion(""));
    }
}
