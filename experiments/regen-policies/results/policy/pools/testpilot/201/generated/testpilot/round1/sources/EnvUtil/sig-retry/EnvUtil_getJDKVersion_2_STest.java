package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_getJDKVersion_2_STest {

    @Test
    public void testGetJDKVersion() {
        // Standard Java 8 version string (legacy format)
        assertEquals("Legacy 1.x format should yield major version 8",
                8, EnvUtil.getJDKVersion("1.8.0_231"));

        // Java 11 version string (new format)
        assertEquals("New format should yield major version 11",
                11, EnvUtil.getJDKVersion("11.0.2"));

        // Java 9 without any dot suffix
        assertEquals("Version without dot should be parsed correctly",
                9, EnvUtil.getJDKVersion("9"));

        // Empty input should be handled gracefully (treated as unknown)
        assertEquals("Empty input should return 0",
                0, EnvUtil.getJDKVersion(""));

        // Completely malformed string should return 0
        assertEquals("Malformed version string should return 0",
                0, EnvUtil.getJDKVersion("not-a-version"));
    }
}
