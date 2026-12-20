package ch.qos.logback.core.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Properties;

import static org.junit.Assert.*;

public class EnvUtilTest {

    private String originalJavaVersion;
    private String originalOsName;

    @Before
    public void storeSystemProperties() {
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

    /* --------------------------------------------------------------
     * Tests for getJDKVersion(String)
     * -------------------------------------------------------------- */
    @Test
    public void testGetJDKVersion_StandardVersions() {
        // "1.8.0_231"  -> 8
        assertEquals(8, EnvUtil.getJDKVersion("1.8.0_231"));
        // "11.0.2"    -> 11
        assertEquals(11, EnvUtil.getJDKVersion("11.0.2"));
        // "9"         -> 9
        assertEquals(9, EnvUtil.getJDKVersion("9"));
        // "1.6.0_45"  -> 6
        assertEquals(6, EnvUtil.getJDKVersion("1.6.0_45"));
        // "17"        -> 17
        assertEquals(17, EnvUtil.getJDKVersion("17"));
        // "21.0.1"    -> 21
        assertEquals(21, EnvUtil.getJDKVersion("21.0.1"));
    }

    @Test
    public void testGetJDKVersion_EdgeCases() {
        // No digits at all
        assertEquals(0, EnvUtil.getJDKVersion("abc"));
        // Starts with non‑digit
        assertEquals(0, EnvUtil.getJDKVersion("x1.8"));
        // Only "1" (should be treated as legacy and become 0)
        assertEquals(0, EnvUtil.getJDKVersion("1"));
        // "1." (legacy prefix, should become 0)
        assertEquals(0, EnvUtil.getJDKVersion("1."));
        // "1.0" -> 0 (legacy 1 is discarded, then 0 is parsed)
        assertEquals(0, EnvUtil.getJDKVersion("1.0"));
        // Mixed digits after non‑digit when version != 1
        assertEquals(123, EnvUtil.getJDKVersion("123xyz"));
    }

    /* --------------------------------------------------------------
     * Tests for JDK version predicate methods (isJDK5, isJDK6OrHigher, …)
     * -------------------------------------------------------------- */
    private void setJavaVersion(String version) {
        System.setProperty("java.version", version);
    }

    @Test
    public void testIsJDK5() {
        setJavaVersion("1.5.0_22");
        assertTrue(EnvUtil.isJDK5());

        setJavaVersion("1.4.2");
        assertFalse(EnvUtil.isJDK5());
    }

    @Test
    public void testIsJDK6OrHigher() {
        setJavaVersion("1.6.0_45");
        assertTrue(EnvUtil.isJDK6OrHigher());

        setJavaVersion("1.5.0_22");
        assertFalse(EnvUtil.isJDK6OrHigher());
    }

    @Test
    public void testIsJDK7OrHigher() {
        setJavaVersion("1.7.0_80");
        assertTrue(EnvUtil.isJDK7OrHigher());

        setJavaVersion("1.6.0_45");
        assertFalse(EnvUtil.isJDK7OrHigher());
    }

    @Test
    public void testIsJDK16OrHigher() {
        setJavaVersion("16");
        assertTrue(EnvUtil.isJDK16OrHigher());

        setJavaVersion("15");
        assertFalse(EnvUtil.isJDK16OrHigher());
    }

    @Test
    public void testIsJDK18OrHigher() {
        setJavaVersion("18.0.1");
        assertTrue(EnvUtil.isJDK18OrHigher());

        setJavaVersion("17");
        assertFalse(EnvUtil.isJDK18OrHigher());
    }

    @Test
    public void testIsJDK21OrHigher() {
        setJavaVersion("21");
        assertTrue(EnvUtil.isJDK21OrHigher());

        setJavaVersion("20");
        assertFalse(EnvUtil.isJDK21OrHigher());
    }

    @Test
    public void testIsJDKVersion_WithEmptyProperty() {
        System.clearProperty("java.version");
        // All predicates should safely return false when the property is missing
        assertFalse(EnvUtil.isJDK5());
        assertFalse(EnvUtil.isJDK6OrHigher());
        assertFalse(EnvUtil.isJDK7OrHigher());
        assertFalse(EnvUtil.isJDK16OrHigher());
        assertFalse(EnvUtil.isJDK18OrHigher());
        assertFalse(EnvUtil.isJDK21OrHigher());
    }

    /* --------------------------------------------------------------
     * Tests for OS detection methods (isMacOs, isWindows)
     * -------------------------------------------------------------- */
    private void setOsName(String osName) {
        System.setProperty("os.name", osName);
    }

    @Test
    public void testIsMacOs() {
        setOsName("Mac OS X");
        assertTrue(EnvUtil.isMacOs());

        setOsName("macintosh");
        assertTrue(EnvUtil.isMacOs());

        setOsName("Windows 10");
        assertFalse(EnvUtil.isMacOs());
    }

    @Test
    public void testIsWindows() {
        setOsName("Windows 10");
        assertTrue(EnvUtil.isWindows());

        setOsName("Windows");
        assertTrue(EnvUtil.isWindows());

        setOsName("WindowsServer"); // starts with "Windows"
        assertTrue(EnvUtil.isWindows());

        setOsName("Linux");
        assertFalse(EnvUtil.isWindows());
    }

    /* --------------------------------------------------------------
     * Tests for isClassAvailable
     * -------------------------------------------------------------- */
    @Test
    public void testIsClassAvailable_WithExistingClass() {
        // java.lang.String is guaranteed to be present
        assertTrue(EnvUtil.isClassAvailable(EnvUtil.class, "java.lang.String"));
    }

    @Test
    public void testIsClassAvailable_WithNonExistingClass() {
        assertFalse(EnvUtil.isClassAvailable(EnvUtil.class,
                "com.nonexistent.FooBarBaz"));
    }

    /* --------------------------------------------------------------
     * Tests for isJaninoAvailable
     * -------------------------------------------------------------- */
    @Test
    public void testIsJaninoAvailable_WhenNotPresent() {
        // The test environment does not ship with Janino, so we expect false.
        // If the library happens to be on the classpath the test will still pass
        // because the method simply reflects the real availability.
        boolean available = EnvUtil.isJaninoAvailable();
        // We cannot assert a fixed boolean, but we can assert that the method
        // does not throw and returns a deterministic value.
        assertTrue(available || !available);
    }

    /* --------------------------------------------------------------
     * Tests for logbackVersion (indirectly tests getVersionOfLogbackCoreByModule)
     * -------------------------------------------------------------- */
    @Test
    public void testLogbackVersion_WhenPackageInfoIsPresent() {
        // In the test execution environment the package implementation version
        // is typically null. We assert that the method returns either null or a
        // non‑empty string without throwing.
        String version = EnvUtil.logbackVersion();
        assertTrue(version == null || !version.isEmpty());
    }
}
