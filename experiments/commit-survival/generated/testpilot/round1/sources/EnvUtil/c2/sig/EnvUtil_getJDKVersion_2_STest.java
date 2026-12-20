package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_getJDKVersion_2_STest {

    @Test
    public void testGetJDKVersion() {
        // Classic pre‑Java‑9 version strings
        assertEquals(8, EnvUtil.getJDKVersion("1.8.0_231"));
        assertEquals(7, EnvUtil.getJDKVersion("1.7.0_80"));
        assertEquals(6, EnvUtil.getJDKVersion("1.6.0_45"));

        // Java 9 and later version strings
        assertEquals(9, EnvUtil.getJDKVersion("9"));
        assertEquals(11, EnvUtil.getJDKVersion("11.0.2"));
        assertEquals(17, EnvUtil.getJDKVersion("17.0.1"));
        assertEquals(20, EnvUtil.getJDKVersion("20"));

        // Edge cases: null, empty and malformed strings should yield 0
        assertEquals(0, EnvUtil.getJDKVersion(null));
        assertEquals(0, EnvUtil.getJDKVersion(""));
        assertEquals(0, EnvUtil.getJDKVersion("invalid"));
    }
}
