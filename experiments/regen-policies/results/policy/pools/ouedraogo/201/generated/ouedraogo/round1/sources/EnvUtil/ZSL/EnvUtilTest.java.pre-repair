package ch.qos.logback.core.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EnvUtilTest {

    private String originalJavaVersion;
    private String originalOsName;

    @Before
    public void saveSystemProperties() {
        originalJavaVersion = System.getProperty("java.version");
        originalOsName = System.getProperty("os.name");
    }

    @After
    public void restoreSystemProperties() {
        if (originalJavaVersion != null) {
            System.setProperty("java.version", originalJavaVersion);
        } else {
            System.clearProperty("java.version");
        }

        if (originalOsName != null) {
            System.setProperty("os.name", originalOsName);
        } else {
            System.clearProperty("os.name");
        }
    }

    /* -------------------------------------------------
     * Tests for getJDKVersion
     * ------------------------------------------------- */
    @Test
    public void testGetJDKVersion_simpleDigits() {
        assertEquals(8, EnvUtil.getJDKVersion("8"));
        assertEquals(11, EnvUtil.getJDKVersion("11"));
        assertEquals(21, EnvUtil.getJDKVersion("21"));
    }

    @Test
    public void testGetJDKVersion_legacyPrefix() {
        // legacy JDK strings start with "1."
        assertEquals(5, EnvUtil.getJDKVersion("1.5.0"));
        assertEquals(6, EnvUtil.getJDKVersion("1.6.0_45"));
        assertEquals(7, EnvUtil.getJDKVersion("1.7.0"));
        assertEquals(8, EnvUtil.getJDKVersion("1.8.0_231"));
    }

    @Test
    public void testGetJDKVersion_mixedNonDigitStopsParsing() {
        assertEquals(9, EnvUtil.getJDKVersion("9.0.1"));
        assertEquals(10, EnvUtil.getJDKVersion("10-ea"));
        // after encountering a non‑digit when version != 1, parsing stops
        assertEquals(12, EnvUtil.getJDKVersion("12b"));
    }

    @Test
    public void testGetJDKVersion_invalidStringReturnsZero() {
        assertEquals(0, EnvUtil.getJDKVersion(""));
        assertEquals(0, EnvUtil.getJDKVersion("abc"));
    }

    /* -------------------------------------------------
     * Tests for JDK version predicate helpers
     * ------------------------------------------------- */
    @Test
    public void testJDKVersionPredicates_forVariousVersions() {
        // Simulate JDK 1.8
        System.setProperty("java.version", "1.8.0_231");
        assertTrue(EnvUtil.isJDK5());
        assertTrue(EnvUtil.isJDK6OrHigher());
        assertTrue(EnvUtil.isJDK7OrHigher());
        assertTrue(EnvUtil.isJDK16OrHigher() ? false : true); // JDK 16 predicate should be false
        assertFalse(EnvUtil.isJDK16OrHigher());
        assertFalse(EnvUtil.isJDK18OrHigher());
        assertFalse(EnvUtil.isJDK21OrHigher());

        // Simulate JDK 11
        System.setProperty("java.version", "11.0.2");
        assertTrue(EnvUtil.isJDK5());
        assertTrue(EnvUtil.isJDK6OrHigher());
        assertTrue(EnvUtil.isJDK7OrHigher());
        assertTrue(EnvUtil.isJDK16OrHigher() ? false : true); // still false
        assertFalse(EnvUtil.isJDK16OrHigher());
        assertFalse(EnvUtil.isJDK18OrHigher());
        assertFalse(EnvUtil.isJDK21OrHigher());

        // Simulate JDK 21
        System.setProperty("java.version", "21");
        assertTrue(EnvUtil.isJDK5());
        assertTrue(EnvUtil.isJDK6OrHigher());
        assertTrue(EnvUtil.isJDK7OrHigher());
        assertTrue(EnvUtil.isJDK16OrHigher());
        assertTrue(EnvUtil.isJDK18OrHigher());
        assertTrue(EnvUtil.isJDK21OrHigher());
    }

    @Test
    public void testJDKVersionPredicates_whenVersionStringEmpty() {
        System.clearProperty("java.version");
        // Empty string leads to false for all predicates
        assertFalse(EnvUtil.isJDK5());
        assertFalse(EnvUtil.isJDK6OrHigher());
        assertFalse(EnvUtil.isJDK7OrHigher());
        assertFalse(EnvUtil.isJDK16OrHigher());
        assertFalse(EnvUtil.isJDK18OrHigher());
        assertFalse(EnvUtil.isJDK21OrHigher());
    }

    /* -------------------------------------------------
     * Tests for OS detection helpers
     * ------------------------------------------------- */
    @Test
    public void testIsMacOs_trueWhenMacInName() {
        System.setProperty("os.name", "Mac OS X");
        assertTrue(EnvUtil.isMacOs());

        System.setProperty("os.name", "macintosh");
        assertTrue(EnvUtil.isMacOs());
    }

    @Test
    public void testIsMacOs_falseWhenNotMac() {
        System.setProperty("os.name", "Windows 10");
        assertFalse(EnvUtil.isMacOs());

        System.setProperty("os.name", "Linux");
        assertFalse(EnvUtil.isMacOs());
    }

    @Test
    public void testIsWindows_trueWhenStartsWithWindows() {
        System.setProperty("os.name", "Windows 10");
        assertTrue(EnvUtil.isWindows());

        System.setProperty("os.name", "WindowsServer");
        assertTrue(EnvUtil.isWindows());
    }

    @Test
    public void testIsWindows_falseWhenNotWindows() {
        System.setProperty("os.name", "Mac OS X");
        assertFalse(EnvUtil.isWindows());

        System.setProperty("os.name", "Linux");
        assertFalse(EnvUtil.isWindows());
    }

    /* -------------------------------------------------
     * Tests for class availability helpers
     * ------------------------------------------------- */
    @Test
    public void testIsClassAvailable_existingClass() {
        assertTrue(EnvUtil.isClassAvailable(EnvUtil.class, "java.lang.String"));
        assertTrue(EnvUtil.isClassAvailable(EnvUtil.class, "java.util.ArrayList"));
    }

    @Test
    public void testIsClassAvailable_nonExistingClass() {
        assertFalse(EnvUtil.isClassAvailable(EnvUtil.class, "com.nonexistent.FooBar"));
    }

    @Test
    public void testIsJaninoAvailable_behaviourDependsOnClasspath() {
        // The result is environment‑dependent; we only assert that the method
        // returns a boolean and does not throw.
        boolean result = EnvUtil.isJaninoAvailable();
        assertThat(result, anyOf(is(true), is(false)));
    }

    /* -------------------------------------------------
     * Tests for logbackVersion()
     * ------------------------------------------------- */
    @Test
    public void testLogbackVersion_returnsPackageImplementationVersionOrNull() {
        // The test environment usually does not embed a module version.
        // We therefore verify that the method returns whatever the package
        // metadata provides (which may be null) without throwing.
        String version = EnvUtil.logbackVersion();
        // The version can be null (most common) or a non‑empty string.
        assertTrue(version == null || !version.isEmpty());
    }
}
