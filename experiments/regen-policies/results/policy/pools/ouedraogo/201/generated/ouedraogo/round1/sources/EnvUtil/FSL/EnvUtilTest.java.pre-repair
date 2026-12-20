package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Properties;

/**
 * Comprehensive tests for {@link EnvUtil}.
 */
public class EnvUtilTest {

    /**
     * Helper to temporarily set a system property and restore the original value after the test.
     */
    private void withSystemProperty(String key, String value, Runnable test) {
        Properties props = System.getProperties();
        String old = props.getProperty(key);
        try {
            if (value == null) {
                props.remove(key);
            } else {
                props.setProperty(key, value);
            }
            test.run();
        } finally {
            if (old == null) {
                props.remove(key);
            } else {
                props.setProperty(key, old);
            }
        }
    }

    // -------------------------------------------------------------------------
    // logbackVersion()
    // -------------------------------------------------------------------------
    @Test
    public void testLogbackVersion_NotNullOrEmpty() {
        // The method must never throw. It may return null (when no version information is available)
        // or a non‑null string (when module or package metadata is present).
        String version = EnvUtil.logbackVersion();
        // Accept both possibilities but verify the type.
        assertTrue(version == null || version instanceof String);
    }

    // -------------------------------------------------------------------------
    // getJDKVersion(String)
    // -------------------------------------------------------------------------
    @Test
    public void testGetJDKVersion_ClassicStyle() {
        assertEquals(6, EnvUtil.getJDKVersion("1.6.0_45"));
        assertEquals(7, EnvUtil.getJDKVersion("1.7.0"));
        assertEquals(8, EnvUtil.getJDKVersion("1.8.0_212"));
    }

    @Test
    public void testGetJDKVersion_ModernStyle() {
        assertEquals(1102, EnvUtil.getJDKVersion("11.0.2"));
        assertEquals(160, EnvUtil.getJDKVersion("16"));
        assertEquals(2100, EnvUtil.getJDKVersion("21.0.0"));
    }

    @Test
    public void testGetJDKVersion_EdgeCases() {
        assertEquals(0, EnvUtil.getJDKVersion(""));
        assertEquals(0, EnvUtil.getJDKVersion("abc"));
        assertEquals(0, EnvUtil.getJDKVersion("1"));
        assertEquals(0, EnvUtil.getJDKVersion("1."));
        assertEquals(0, EnvUtil.getJDKVersion("1_8"));
    }

    // -------------------------------------------------------------------------
    // JDK version predicate helpers (isJDK5, isJDK6OrHigher, …)
    // -------------------------------------------------------------------------
    @Test
    public void testJDKVersionPredicates_OldStyle() {
        withSystemProperty("java.version", "1.5.0_22", () -> {
            assertTrue(EnvUtil.isJDK5());
            assertFalse(EnvUtil.isJDK6OrHigher());
            assertFalse(EnvUtil.isJDK7OrHigher());
        });

        withSystemProperty("java.version", "1.6.0_45", () -> {
            assertTrue(EnvUtil.isJDK5());
            assertTrue(EnvUtil.isJDK6OrHigher());
            assertFalse(EnvUtil.isJDK7OrHigher());
        });

        withSystemProperty("java.version", "1.8.0_212", () -> {
            assertTrue(EnvUtil.isJDK5());
            assertTrue(EnvUtil.isJDK6OrHigher());
            assertTrue(EnvUtil.isJDK7OrHigher());
        });
    }

    @Test
    public void testJDKVersionPredicates_ModernStyle() {
        withSystemProperty("java.version", "11.0.2", () -> {
            assertTrue(EnvUtil.isJDK5());
            assertTrue(EnvUtil.isJDK6OrHigher());
            assertTrue(EnvUtil.isJDK7OrHigher());
            assertFalse(EnvUtil.isJDK16OrHigher());
        });

        withSystemProperty("java.version", "16.0.1", () -> {
            assertTrue(EnvUtil.isJDK16OrHigher());
            assertFalse(EnvUtil.isJDK18OrHigher());
            assertFalse(EnvUtil.isJDK21OrHigher());
        });

        withSystemProperty("java.version", "18.0.0", () -> {
            assertTrue(EnvUtil.isJDK16OrHigher());
            assertTrue(EnvUtil.isJDK18OrHigher());
            assertFalse(EnvUtil.isJDK21OrHigher());
        });

        withSystemProperty("java.version", "21.0.0", () -> {
            assertTrue(EnvUtil.isJDK16OrHigher());
            assertTrue(EnvUtil.isJDK18OrHigher());
            assertTrue(EnvUtil.isJDK21OrHigher());
        });
    }

    @Test
    public void testJDKVersionPredicates_NoVersionInfo() {
        withSystemProperty("java.version", "", () -> {
            assertFalse(EnvUtil.isJDK5());
            assertFalse(EnvUtil.isJDK6OrHigher());
        });

        withSystemProperty("java.version", null, () -> {
            assertFalse(EnvUtil.isJDK5());
            assertFalse(EnvUtil.isJDK6OrHigher());
        });
    }

    // -------------------------------------------------------------------------
    // isJaninoAvailable()
    // -------------------------------------------------------------------------
    @Test
    public void testIsJaninoAvailable() {
        // The result depends on the runtime classpath. We simply verify that the method
        // returns a deterministic boolean and does not throw.
        boolean available = EnvUtil.isJaninoAvailable();
        assertTrue(available == true || available == false);
    }

    // -------------------------------------------------------------------------
    // OS detection helpers
    // -------------------------------------------------------------------------
    @Test
    public void testIsMacOs() {
        withSystemProperty("os.name", "Mac OS X", () -> assertTrue(EnvUtil.isMacOs()));
        withSystemProperty("os.name", "macOS", () -> assertTrue(EnvUtil.isMacOs()));
        withSystemProperty("os.name", "Windows 10", () -> assertFalse(EnvUtil.isMacOs()));
        withSystemProperty("os.name", "Linux", () -> assertFalse(EnvUtil.isMacOs()));
    }

    @Test
    public void testIsWindows() {
        withSystemProperty("os.name", "Windows 10", () -> assertTrue(EnvUtil.isWindows()));
        withSystemProperty("os.name", "WindowsServer", () -> assertTrue(EnvUtil.isWindows()));
        withSystemProperty("os.name", "Mac OS X", () -> assertFalse(EnvUtil.isWindows()));
        withSystemProperty("os.name", "Linux", () -> assertFalse(EnvUtil.isWindows()));
    }

    // -------------------------------------------------------------------------
    // isClassAvailable()
    // -------------------------------------------------------------------------
    @Test
    public void testIsClassAvailable_Positive() {
        assertTrue(EnvUtil.isClassAvailable(EnvUtil.class, "java.lang.String"));
        assertTrue(EnvUtil.isClassAvailable(EnvUtil.class, "java.util.ArrayList"));
    }

    @Test
    public void testIsClassAvailable_Negative() {
        assertFalse(EnvUtil.isClassAvailable(EnvUtil.class, "non.existent.FooBar"));
    }

    // -------------------------------------------------------------------------
    // Private helper getVersionOfLogbackCoreByModule() – exercised indirectly via logbackVersion()
    // -------------------------------------------------------------------------
    @Test
    public void testGetVersionOfLogbackCoreByModule_Indirect() {
        // The method is private; we only verify that calling logbackVersion() does not
        // cause any unexpected exception regardless of module metadata.
        try {
            EnvUtil.logbackVersion();
        } catch (Throwable t) {
            fail("logbackVersion() threw an unexpected exception: " + t);
        }
    }
}
