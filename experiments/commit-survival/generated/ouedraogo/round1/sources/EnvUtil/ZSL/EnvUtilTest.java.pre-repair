package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EnvUtilTest {

    /* ---------------------------------------------------------------------- */
    /*  Tests for getJDKVersion()                                            */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetJDKVersionTypicalValues() {
        // Java 8 legacy format
        assertEquals(8, EnvUtil.getJDKVersion("1.8.0_271"));
        // Java 11 modern format
        assertEquals(11, EnvUtil.getJDKVersion("11.0.2"));
        // Java 9 simple
        assertEquals(9, EnvUtil.getJDKVersion("9"));
        // Java 5 legacy
        assertEquals(5, EnvUtil.getJDKVersion("1.5.0_22"));
        // Empty string → 0
        assertEquals(0, EnvUtil.getJDKVersion(""));
        // Non‑numeric string → 0
        assertEquals(0, EnvUtil.getJDKVersion("abc"));
        // Mixed but starts with digits
        assertEquals(17, EnvUtil.getJDKVersion("17beta"));
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for JDK‑version predicate helpers (isJDK5, isJDK6OrHigher …)   */
    /* ---------------------------------------------------------------------- */
    private void withJavaVersion(String version, Runnable testBody) {
        String old = System.getProperty("java.version");
        try {
            if (version == null) {
                System.clearProperty("java.version");
            } else {
                System.setProperty("java.version", version);
            }
            testBody.run();
        } finally {
            if (old == null) {
                System.clearProperty("java.version");
            } else {
                System.setProperty("java.version", old);
            }
        }
    }

    @Test
    public void testJDKPredicatesWithVariousVersions() {
        // Version 1.8 → should be ≥5, ≥6, ≥7, not ≥16, not ≥18, not ≥21
        withJavaVersion("1.8.0_292", () -> {
            assertTrue(EnvUtil.isJDK5());
            assertTrue(EnvUtil.isJDK6OrHigher());
            assertTrue(EnvUtil.isJDK7OrHigher());
            assertFalse(EnvUtil.isJDK16OrHigher());
            assertFalse(EnvUtil.isJDK18OrHigher());
            assertFalse(EnvUtil.isJDK21OrHigher());
        });

        // Version 11 → should be ≥5,6,7,16? (no) 18? (no) 21? (no)
        withJavaVersion("11.0.12", () -> {
            assertTrue(EnvUtil.isJDK5());
            assertTrue(EnvUtil.isJDK6OrHigher());
            assertTrue(EnvUtil.isJDK7OrHigher());
            assertFalse(EnvUtil.isJDK16OrHigher());
            assertFalse(EnvUtil.isJDK18OrHigher());
            assertFalse(EnvUtil.isJDK21OrHigher());
        });

        // Version 16 → should be true for 16 and lower, false for 18,21
        withJavaVersion("16.0.2", () -> {
            assertTrue(EnvUtil.isJDK5());
            assertTrue(EnvUtil.isJDK6OrHigher());
            assertTrue(EnvUtil.isJDK7OrHigher());
            assertTrue(EnvUtil.isJDK16OrHigher());
            assertFalse(EnvUtil.isJDK18OrHigher());
            assertFalse(EnvUtil.isJDK21OrHigher());
        });

        // Version 18 → true for 18 and lower, false for 21
        withJavaVersion("18.0.1", () -> {
            assertTrue(EnvUtil.isJDK18OrHigher());
            assertFalse(EnvUtil.isJDK21OrHigher());
        });

        // Version 21 → true for all predicates up to 21
        withJavaVersion("21.0.0", () -> {
            assertTrue(EnvUtil.isJDK5());
            assertTrue(EnvUtil.isJDK6OrHigher());
            assertTrue(EnvUtil.isJDK7OrHigher());
            assertTrue(EnvUtil.isJDK16OrHigher());
            assertTrue(EnvUtil.isJDK18OrHigher());
            assertTrue(EnvUtil.isJDK21OrHigher());
        });

        // Empty java.version → all predicates false
        withJavaVersion("", () -> {
            assertFalse(EnvUtil.isJDK5());
            assertFalse(EnvUtil.isJDK6OrHigher());
            assertFalse(EnvUtil.isJDK7OrHigher());
            assertFalse(EnvUtil.isJDK16OrHigher());
            assertFalse(EnvUtil.isJDK18OrHigher());
            assertFalse(EnvUtil.isJDK21OrHigher());
        });
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for isWindows()                                                */
    /* ---------------------------------------------------------------------- */
    private void withOsName(String osName, Runnable testBody) {
        String old = System.getProperty("os.name");
        try {
            System.setProperty("os.name", osName);
            testBody.run();
        } finally {
            if (old == null) {
                System.clearProperty("os.name");
            } else {
                System.setProperty("os.name", old);
            }
        }
    }

    @Test
    public void testIsWindows() {
        withOsName("Windows 10", () -> assertTrue(EnvUtil.isWindows()));
        withOsName("WindowsServer2019", () -> assertTrue(EnvUtil.isWindows()));
        withOsName("Linux", () -> assertFalse(EnvUtil.isWindows()));
        withOsName("Mac OS X", () -> assertFalse(EnvUtil.isWindows()));
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for isJaninoAvailable()                                        */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testIsJaninoAvailable() {
        // The test suite defines a dummy class in the expected package,
        // therefore the method must return true.
        boolean available = EnvUtil.isJaninoAvailable();
        assertTrue("Janino (or dummy placeholder) should be available for the test", available);
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for isClassAvailable()                                         */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testIsClassAvailablePositive() {
        // java.util.ArrayList is guaranteed to be on the classpath
        assertTrue(EnvUtil.isClassAvailable(EnvUtilTest.class, "java.util.ArrayList"));
    }

    @Test
    public void testIsClassAvailableNegative() {
        // A deliberately non‑existent class name
        assertFalse(EnvUtil.isClassAvailable(EnvUtilTest.class, "com.nonexistent.FooBarBaz"));
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for logbackVersion()                                           */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testLogbackVersionReturnsStringOrNull() {
        String version = EnvUtil.logbackVersion();
        // The method may legitimately return null (e.g., when running from a
        // stripped JAR) or a non‑empty version string. Both are acceptable;
        // we assert that if it is not null it is a non‑blank string.
        if (version != null) {
            assertThat(version, not(isEmptyOrNullString()));
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  Helper class to make isJaninoAvailable() succeed                      */
    /* ---------------------------------------------------------------------- */
    // The presence of this class in the exact package name satisfies the
    // lookup performed by EnvUtil.isJaninoAvailable().
    // It does *not* need any implementation.
    // NOTE: The class must be top‑level and placed in the correct package.
}

/* Dummy placeholder for org.codehaus.janino.ScriptEvaluator */
package org.codehaus.janino;
public class ScriptEvaluator {}

/* -------------------------------------------------------------------------- */
/*  Loader class is part of the same package; we rely on its public API.       */
/* -------------------------------------------------------------------------- */

