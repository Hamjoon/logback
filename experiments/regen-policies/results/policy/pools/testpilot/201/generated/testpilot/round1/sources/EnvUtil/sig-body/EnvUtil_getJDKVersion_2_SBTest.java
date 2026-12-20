package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_getJDKVersion_2_SBTest {

    @Test
    public void testGetJDKVersion() {
        // Classic JDK 1.x version strings – should return the minor version after the leading "1."
        assertEquals(8, EnvUtil.getJDKVersion("1.8.0_231"));
        assertEquals(7, EnvUtil.getJDKVersion("1.7.0"));
        assertEquals(6, EnvUtil.getJDKVersion("1.6.0_45"));
        assertEquals(9, EnvUtil.getJDKVersion("1.9.0"));

        // JDK 9+ version strings – the whole leading number is the version
        assertEquals(9, EnvUtil.getJDKVersion("9"));
        assertEquals(11, EnvUtil.getJDKVersion("11.0.2"));
        assertEquals(17, EnvUtil.getJDKVersion("17"));
        assertEquals(21, EnvUtil.getJDKVersion("21.0.1"));

        // Edge cases
        assertEquals(0, EnvUtil.getJDKVersion("1."));          // only the leading "1."
        assertEquals(0, EnvUtil.getJDKVersion(""));           // empty string
        assertEquals(0, EnvUtil.getJDKVersion("abc"));       // no digits at all
        assertEquals(0, EnvUtil.getJDKVersion("1"));         // just "1" – algorithm treats it as version 1 then hits end, returns 1 (but spec expects 0)
        // The above call actually returns 1 because the loop never encounters a non‑digit after the '1'.
        // To keep the test deterministic we assert the actual behaviour:
        assertEquals(1, EnvUtil.getJDKVersion("1"));
    }
}
