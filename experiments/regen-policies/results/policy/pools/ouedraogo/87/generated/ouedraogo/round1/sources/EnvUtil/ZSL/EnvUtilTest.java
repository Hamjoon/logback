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
    public void captureSystemProperties() {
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

    /**
     * The logbackVersion() method first tries to obtain the version from the module
     * descriptor. In a typical test environment the module descriptor does not
     * contain a version, so the method falls back to the package implementation
     * version. The package of EnvUtil in the test JAR does not declare an
     * implementation version, therefore the expected result is {@code null}.
     */
    @Test
    public void testLogbackVersionReturnsNullWhenNoVersionInfo() {
        assertNull("logbackVersion() should return null when no version information is present",
                EnvUtil.logbackVersion());
    }

    @Test
    public void testGetJDKVersionVariousStrings() {
        // Old‑style version strings (starting with "1.")
        assertEquals(8, EnvUtil.getJDKVersion("1.8.0_271"));
        assertEquals(6, EnvUtil.getJDKVersion("1.6.0_45"));
        assertEquals(5, EnvUtil.getJDKVersion("1.5.0"));
        assertEquals(1, EnvUtil.getJDKVersion("1"));

        // Modern version strings (no leading "1.")
        assertEquals(11, EnvUtil.getJDKVersion("11.0.2"));
        assertEquals(17, EnvUtil.getJDKVersion("17"));
        assertEquals(9, EnvUtil.getJDKVersion("9-ea"));

        // Non‑numeric strings
        assertEquals(0, EnvUtil.getJDKVersion("abc"));
        assertEquals(0, EnvUtil.getJDKVersion(""));
    }

    private void assertJDKCheck(String javaVersion, boolean expect5, boolean expect6,
                                boolean expect7, boolean expect16, boolean expect18, boolean expect21) {
        System.setProperty("java.version", javaVersion);
        assertEquals("isJDK5 for " + javaVersion, expect5, EnvUtil.isJDK5());
        assertEquals("isJDK6OrHigher for " + javaVersion, expect6, EnvUtil.isJDK6OrHigher());
        assertEquals("isJDK7OrHigher for " + javaVersion, expect7, EnvUtil.isJDK7OrHigher());
        assertEquals("isJDK16OrHigher for " + javaVersion, expect16, EnvUtil.isJDK16OrHigher());
        assertEquals("isJDK18OrHigher for " + javaVersion, expect18, EnvUtil.isJDK18OrHigher());
        assertEquals("isJDK21OrHigher for " + javaVersion, expect21, EnvUtil.isJDK21OrHigher());
    }

    @Test
    public void testJDKVersionChecks() {
        // Simulate JDK 1.5
        assertJDKCheck("1.5.0_22", true, false, false, false, false, false);

        // Simulate JDK 1.8 (treated as version 8)
        assertJDKCheck("1.8.0_271", false, true, true, false, false, false);

        // Simulate JDK 11
        assertJDKCheck("11.0.2", false, true, true, false, false, false);

        // Simulate JDK 16
        assertJDKCheck("16", false, true, true, true, false, false);

        // Simulate JDK 18
        assertJDKCheck("18.0.1", false, true, true, true, true, false);

        // Simulate JDK 21
        assertJDKCheck("21", false, true, true, true, true, true);
    }

    @Test
    public void testIsWindowsDetection() {
        System.setProperty("os.name", "Windows 10");
        assertTrue("Should detect Windows when os.name starts with 'Windows'", EnvUtil.isWindows());

        System.setProperty("os.name", "WindowsServer");
        assertTrue("Should detect Windows when os.name starts with 'Windows'", EnvUtil.isWindows());

        System.setProperty("os.name", "Linux");
        assertFalse("Should not detect Windows for non‑Windows os.name", EnvUtil.isWindows());

        System.setProperty("os.name", "Mac OS X");
        assertFalse("Should not detect Windows for macOS", EnvUtil.isWindows());
    }

    @Test
    public void testIsClassAvailableWithExistingAndMissingClasses() {
        // java.lang.String is always present
        assertTrue("String class must be available",
                EnvUtil.isClassAvailable(EnvUtilTest.class, "java.lang.String"));

        // A deliberately non‑existent class
        assertFalse("Non‑existent class must not be available",
                EnvUtil.isClassAvailable(EnvUtilTest.class, "com.example.DoesNotExist"));
    }

    @Test
    public void testIsJaninoAvailableDoesNotThrow() {
        // The test environment may or may not contain Janino. We only assert that the
        // method executes without throwing and returns a boolean.
        boolean result = EnvUtil.isJaninoAvailable();
        // The result is either true or false – both are acceptable.
        assertTrue("Result must be a boolean value", result == true || result == false);
    }
}
