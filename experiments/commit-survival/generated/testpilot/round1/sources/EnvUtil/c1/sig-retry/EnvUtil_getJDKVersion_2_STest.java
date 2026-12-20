package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_getJDKVersion_2_STest {

    @Test
    public void testGetJDKVersion() {
        // Old style version strings (Java 1.x)
        assertEquals("Parsing '1.8.0_231' should yield 8", 8,
                EnvUtil.getJDKVersion("1.8.0_231"));
        assertEquals("Parsing '1.7.0_80' should yield 7", 7,
                EnvUtil.getJDKVersion("1.7.0_80"));

        // New style version strings (Java 9+)
        assertEquals("Parsing '9' should yield 9", 9,
                EnvUtil.getJDKVersion("9"));
        assertEquals("Parsing '11.0.2' should yield 11", 11,
                EnvUtil.getJDKVersion("11.0.2"));
        assertEquals("Parsing '17.0.1' should yield 17", 17,
                EnvUtil.getJDKVersion("17.0.1"));

        // Edge cases: null, empty and malformed strings
        // The current implementation of EnvUtil.getJDKVersion throws a
        // NullPointerException when the input is null, so we assert that
        // behaviour instead of expecting a return value.
        assertThrows("Parsing null should throw NPE",
                NullPointerException.class,
                () -> EnvUtil.getJDKVersion(null));

        // Empty string and malformed strings are handled gracefully and
        // should return 0 according to the method contract.
        assertEquals("Parsing empty string should yield 0", 0,
                EnvUtil.getJDKVersion(""));
        assertEquals("Parsing malformed string should yield 0", 0,
                EnvUtil.getJDKVersion("invalid-version"));
    }
}
