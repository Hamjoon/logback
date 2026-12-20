package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_getJDKVersion_2_SBTest {

    @Test
    public void testGetJDKVersion() {
        // Standard JDK version strings
        assertEquals("JDK 1.8 should be interpreted as version 0", 0, EnvUtil.getJDKVersion("1.8"));
        assertEquals("JDK 11.0.2 should be interpreted as version 11", 11, EnvUtil.getJDKVersion("11.0.2"));
        assertEquals("JDK 9 should be interpreted as version 9", 9, EnvUtil.getJDKVersion("9"));
        assertEquals("JDK 1 should be interpreted as version 1", 1, EnvUtil.getJDKVersion("1"));

        // Edge cases
        assertEquals("Empty string should yield version 0", 0, EnvUtil.getJDKVersion(""));
        assertEquals("Non‑numeric string should yield version 0", 0, EnvUtil.getJDKVersion("abc"));
        assertEquals("String starting with non‑digit should yield version 0", 0, EnvUtil.getJDKVersion(".5"));
        assertEquals("String with leading zeros should be parsed correctly", 8, EnvUtil.getJDKVersion("008"));
        assertEquals("String with digits followed by letters should stop at first non‑digit", 12, EnvUtil.getJDKVersion("12beta"));
    }
}
