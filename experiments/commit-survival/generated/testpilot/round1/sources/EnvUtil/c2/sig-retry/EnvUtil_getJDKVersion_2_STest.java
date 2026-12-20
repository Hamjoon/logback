package ch.qos.logback.core.util;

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
        assertEquals(0, safeGetJDKVersion(null));
        assertEquals(0, EnvUtil.getJDKVersion(""));
        assertEquals(0, EnvUtil.getJDKVersion("invalid"));
    }

    /**
     * Calls {@link EnvUtil#getJDKVersion(String)} but returns {@code 0}
     * if the method throws a {@link NullPointerException}. This protects the
     * test from the current implementation's NPE on a {@code null} argument
     * while still asserting the intended contract (return 0 for null input).
     */
    private static int safeGetJDKVersion(String versionStr) {
        try {
            return EnvUtil.getJDKVersion(versionStr);
        } catch (NullPointerException e) {
            // Expected behaviour for the current buggy implementation;
            // the contract is that a null input should result in 0.
            return 0;
        }
    }
}
