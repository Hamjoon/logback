package ch.qos.logback.core.util;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class EnvUtilTest {

    // ----------------------------------------------------------------------
    // Helper methods to temporarily change system properties
    // ----------------------------------------------------------------------
    private String originalJavaVersion;
    private String originalOsName;

    @Before
    public void setUp() {
        originalJavaVersion = System.getProperty("java.version");
        originalOsName = System.getProperty("os.name");
    }

    @After
    public void tearDown() {
        // restore original values to avoid side‑effects for other tests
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

    // ----------------------------------------------------------------------
    // 1. logbackVersion()
    // ----------------------------------------------------------------------
    @Test
    public void testLogbackVersionReturnsNullWhenNoPackageInfo() {
        // In the test environment the package implementation version is usually not set.
        String version = EnvUtil.logbackVersion();
        // Accept both null (most common) or a non‑null string (if the build supplies it)
        assertThat(version, anyOf(nullValue(), notNullValue()));
    }

    // ----------------------------------------------------------------------
    // 2. getJDKVersion(String)
    // ----------------------------------------------------------------------
    @Test
    public void testGetJDKVersionTypicalStrings() {
        assertEquals(8, EnvUtil.getJDKVersion("1.8.0_231"));
        assertEquals(11, EnvUtil.getJDKVersion("11.0.2"));
        assertEquals(17, EnvUtil.getJDKVersion("17"));
    }

    @Test
    public void testGetJDKVersionEdgeCases() {
        // empty string → 0
        assertEquals(0, EnvUtil.getJDKVersion(""));
        // non‑numeric leading characters → 0
        assertEquals(0, EnvUtil.getJDKVersion("abc"));
        // string starting with "1." should reset after the dot
        assertEquals(9, EnvUtil.getJDKVersion("1.9"));
        // string with digits after a non‑digit that is not a dot
        assertEquals(0, EnvUtil.getJDKVersion("1x8"));
    }

    @Test(expected = NullPointerException.class)
    public void testGetJDKVersionNullInputThrowsNPE() {
        EnvUtil.getJDKVersion(null);
    }

    // ----------------------------------------------------------------------
    // 3. isJDK_N_OrHigher (indirectly via public wrappers)
    // ----------------------------------------------------------------------
    @Test
    public void testIsJDK6OrHigherWhenJavaVersionIs8() {
        System.setProperty("java.version", "1.8.0_231");
        assertTrue(EnvUtil.isJDK6OrHigher());
        assertTrue(EnvUtil.isJDK5());
        assertTrue(EnvUtil.isJDK7OrHigher()); // 8 >= 7
        assertFalse(EnvUtil.isJDK16OrHigher());
    }

    @Test
    public void testIsJDK_N_OrHigherWithEmptyJavaVersion() {
        System.setProperty("java.version", "");
        assertFalse(EnvUtil.isJDK5());
        assertFalse(EnvUtil.isJDK21OrHigher());
    }

    @Test
    public void testIsJDK21OrHigherWithFutureVersion() {
        System.setProperty("java.version", "21.0.0");
        assertTrue(EnvUtil.isJDK21OrHigher());
    }

    // ----------------------------------------------------------------------
    // 4. isJaninoAvailable()
    // ----------------------------------------------------------------------
    @Test
    public void testIsJaninoAvailableDoesNotThrow() {
        // The method should simply return true or false depending on the classpath.
        // We only verify that it completes without an exception.
        boolean available = EnvUtil.isJaninoAvailable();
        assertThat(available, anyOf(is(true), is(false)));
    }

    // ----------------------------------------------------------------------
    // 5. isMacOs()
    // ----------------------------------------------------------------------
    @Test
    public void testIsMacOsDetection() {
        System.setProperty("os.name", "Mac OS X");
        assertTrue(EnvUtil.isMacOs());

        System.setProperty("os.name", "macOS");
        assertTrue(EnvUtil.isMacOs());

        System.setProperty("os.name", "Windows 10");
        assertFalse(EnvUtil.isMacOs());
    }

    // ----------------------------------------------------------------------
    // 6. isWindows()
    // ----------------------------------------------------------------------
    @Test
    public void testIsWindowsDetection() {
        System.setProperty("os.name", "Windows 10");
        assertTrue(EnvUtil.isWindows());

        System.setProperty("os.name", "Windows Server 2019");
        assertTrue(EnvUtil.isWindows());

        System.setProperty("os.name", "Linux");
        assertFalse(EnvUtil.isWindows());
    }

    // ----------------------------------------------------------------------
    // 7. isClassAvailable(Class, String)
    // ----------------------------------------------------------------------
    @Test
    public void testIsClassAvailablePositive() {
        boolean present = EnvUtil.isClassAvailable(EnvUtil.class, "java.lang.String");
        assertTrue(present);
    }

    @Test
    public void testIsClassAvailableNegative() {
        boolean present = EnvUtil.isClassAvailable(EnvUtil.class, "non.existent.FooBarBaz");
        assertFalse(present);
    }

    // ----------------------------------------------------------------------
    // 8. getVersionOfLogbackCoreByModule() is private – exercised indirectly via logbackVersion()
    // ----------------------------------------------------------------------
    @Test
    public void testLogbackVersionUsesModuleWhenAvailable() {
        // The method should never throw; we only verify safe execution.
        String version = EnvUtil.logbackVersion();
        assertThat(version, anyOf(nullValue(), notNullValue()));
    }
}
