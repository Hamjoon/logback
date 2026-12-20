package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.hamcrest.MatcherAssert;

/**
 * Comprehensive JUnit4 test suite for {@link EnvUtil}.
 */
public class EnvUtilTest {

    // ----------------------------------------------------------------------
    // Tests for logbackVersion()
    // ----------------------------------------------------------------------
    @Test
    public void testLogbackVersionReturnsPackageImplementationVersionOrNull() {
        String version = EnvUtil.logbackVersion();
        // The method may return null (most common) or a non‑empty version string.
        // If a version string is returned, it should consist only of digits and dots.
        if (version != null) {
            assertFalse("Version string should not be empty", version.isEmpty());
            assertThat("Version string should match pattern",
                    version, matchesPattern("^\\d+(\\.\\d+)*$"));
        }
    }

    // ----------------------------------------------------------------------
    // Tests for getJDKVersion(String)
    // ----------------------------------------------------------------------
    @Test
    public void testGetJDKVersionTypicalValues() {
        assertEquals(8, EnvUtil.getJDKVersion("1.8.0_271"));
        assertEquals(11, EnvUtil.getJDKVersion("11.0.2"));
        assertEquals(9, EnvUtil.getJDKVersion("9-ea"));
        assertEquals(17, EnvUtil.getJDKVersion("17.0.1"));
        assertEquals(1, EnvUtil.getJDKVersion("1"));
    }

    @Test
    public void testGetJDKVersionEdgeCases() {
        // Non‑digit characters before any digit -> version stays 0
        assertEquals(0, EnvUtil.getJDKVersion("abc"));
        // Starts with 1 then a non‑digit -> version reset to 0, then stops
        assertEquals(0, EnvUtil.getJDKVersion("1abc"));
        // Starts with 1, then '.' resets to 0, then digits continue
        assertEquals(8, EnvUtil.getJDKVersion("1.8"));
        // Empty string should produce 0 (no digits processed)
        assertEquals(0, EnvUtil.getJDKVersion(""));
    }

    // ----------------------------------------------------------------------
    // Tests for JDK version predicate helpers (isJDK5, isJDK6OrHigher, …)
    // ----------------------------------------------------------------------
    @Test
    public void testJDKVersionPredicatesWithVariousSystemProperties() {
        String original = System.getProperty("java.version");

        try {
            // Simulate JDK 1.8
            System.setProperty("java.version", "1.8.0_292");
            assertTrue(EnvUtil.isJDK5());
            assertTrue(EnvUtil.isJDK6OrHigher());
            assertTrue(EnvUtil.isJDK7OrHigher());
            assertFalse(EnvUtil.isJDK16OrHigher());
            assertFalse(EnvUtil.isJDK18OrHigher());
            assertFalse(EnvUtil.isJDK21OrHigher());

            // Simulate JDK 11
            System.setProperty("java.version", "11.0.15");
            assertTrue(EnvUtil.isJDK5());
            assertTrue(EnvUtil.isJDK6OrHigher());
            assertTrue(EnvUtil.isJDK7OrHigher());
            assertTrue(EnvUtil.isJDK16OrHigher() == false);
            assertTrue(EnvUtil.isJDK18OrHigher() == false);
            assertTrue(EnvUtil.isJDK21OrHigher() == false);

            // Simulate JDK 21
            System.setProperty("java.version", "21");
            assertTrue(EnvUtil.isJDK5());
            assertTrue(EnvUtil.isJDK6OrHigher());
            assertTrue(EnvUtil.isJDK7OrHigher());
            assertTrue(EnvUtil.isJDK16OrHigher());
            assertTrue(EnvUtil.isJDK18OrHigher());
            assertTrue(EnvUtil.isJDK21OrHigher());

            // Simulate malformed version string
            System.setProperty("java.version", "bogus");
            assertFalse(EnvUtil.isJDK5());
            assertFalse(EnvUtil.isJDK6OrHigher());

            // Simulate empty version string
            System.setProperty("java.version", "");
            assertFalse(EnvUtil.isJDK5());

        } finally {
            // Restore original system property
            if (original != null) {
                System.setProperty("java.version", original);
            } else {
                System.clearProperty("java.version");
            }
        }
    }

    // ----------------------------------------------------------------------
    // Tests for isJaninoAvailable()
    // ----------------------------------------------------------------------
    @Test
    public void testIsJaninoAvailableDoesNotThrowAndReturnsBoolean() {
        // The environment may or may not contain Janino; we only assert that the
        // method returns a boolean value without throwing an exception.
        boolean result = EnvUtil.isJaninoAvailable();
        // result is either true or false – both are acceptable.
        assertThat(result, anyOf(is(true), is(false)));
    }

    // ----------------------------------------------------------------------
    // Tests for isWindows()
    // ----------------------------------------------------------------------
    @Test
    public void testIsWindowsWithDifferentOsNames() {
        String original = System.getProperty("os.name");
        try {
            System.setProperty("os.name", "Windows 10");
            assertTrue(EnvUtil.isWindows());

            System.setProperty("os.name", "WindowsServer2019");
            assertTrue(EnvUtil.isWindows());

            System.setProperty("os.name", "Linux");
            assertFalse(EnvUtil.isWindows());

            System.setProperty("os.name", "Mac OS X");
            assertFalse(EnvUtil.isWindows());
        } finally {
            if (original != null) {
                System.setProperty("os.name", original);
            } else {
                System.clearProperty("os.name");
            }
        }
    }

    // ----------------------------------------------------------------------
    // Tests for isClassAvailable(Class, String)
    // ----------------------------------------------------------------------
    @Test
    public void testIsClassAvailablePositiveAndNegativeCases() {
        // Positive case – a core JDK class that is always present.
        assertTrue(EnvUtil.isClassAvailable(EnvUtil.class, "java.lang.String"));

        // Negative case – a class that does not exist.
        assertFalse(EnvUtil.isClassAvailable(EnvUtil.class, "com.nonexistent.FooBar"));
    }

    // ----------------------------------------------------------------------
    // Additional sanity test for private helper logbackVersionByModule()
    // ----------------------------------------------------------------------
    @Test
    public void testLogbackVersionByModuleIsNotExposedButWorksSilently() {
        // The method is private; we only verify that the public wrapper does not
        // throw an exception even when the module descriptor is absent (the usual
        // case when running from the classpath). The earlier test already covered
        // the observable behaviour, so this test simply ensures stability.
        try {
            EnvUtil.logbackVersion();
        } catch (Throwable t) {
            fail("logbackVersion() should not throw any exception, but threw: " + t);
        }
    }
}
