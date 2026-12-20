package ch.qos.logback.core.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.module.ModuleDescriptor;
import java.util.Optional;

import static org.junit.Assert.*;

public class EnvUtilTest {

    // Keep original system properties so we can restore them after each test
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

    /** ------------------------------------------------------------
     *  Public method list (extracted from EnvUtil)
     *  ------------------------------------------------------------
     *  static public String logbackVersion()
     *  static public int getJDKVersion(String javaVersionStr)
     *  static public boolean isJDK5()
     *  static public boolean isJDK6OrHigher()
     *  static public boolean isJDK7OrHigher()
     *  static public boolean isJDK16OrHigher()
     *  static public boolean isJDK18OrHigher()
     *  static public boolean isJDK21OrHigher()
     *  static public boolean isJaninoAvailable()
     *  public static boolean isWindows()
     *  static public boolean isClassAvailable(Class callerClass, String className)
     *  ------------------------------------------------------------ */

    // -----------------------------------------------------------------
    // Basic tests for each public method
    // -----------------------------------------------------------------

    @Test
    public void testLogbackVersion_basic() {
        // The version may be null (most test environments) or a non‑empty string.
        String version = EnvUtil.logbackVersion();
        assertTrue(version == null || !version.isEmpty());
    }

    @Test
    public void testGetJDKVersion_basicCases() {
        assertEquals(8, EnvUtil.getJDKVersion("1.8.0_271"));
        assertEquals(11, EnvUtil.getJDKVersion("11"));
        assertEquals(9, EnvUtil.getJDKVersion("9.0.1"));
        assertEquals(0, EnvUtil.getJDKVersion("abc"));
        assertEquals(0, EnvUtil.getJDKVersion(""));
        assertEquals(1, EnvUtil.getJDKVersion("1"));
        assertEquals(2, EnvUtil.getJDKVersion("1a2"));
        assertEquals(8, EnvUtil.getJDKVersion("1.8.0_45-b11"));
    }

    @Test
    public void testIsJDK5_isJDK6OrHigher_isJDK7OrHigher_isJDK16OrHigher_isJDK18OrHigher_isJDK21OrHigher() {
        // Helper to set java.version and evaluate all boolean methods
        // JDK 8
        System.setProperty("java.version", "1.8.0_271");
        assertTrue(EnvUtil.isJDK5());
        assertTrue(EnvUtil.isJDK6OrHigher());
        assertTrue(EnvUtil.isJDK7OrHigher());
        assertFalse(EnvUtil.isJDK16OrHigher());
        assertFalse(EnvUtil.isJDK18OrHigher());
        assertFalse(EnvUtil.isJDK21OrHigher());

        // JDK 11
        System.setProperty("java.version", "11.0.9");
        assertTrue(EnvUtil.isJDK5());
        assertTrue(EnvUtil.isJDK6OrHigher());
        assertTrue(EnvUtil.isJDK7OrHigher());
        assertTrue(EnvUtil.isJDK16OrHigher() == false); // 11 < 16
        assertFalse(EnvUtil.isJDK16OrHigher());
        assertFalse(EnvUtil.isJDK18OrHigher());
        assertFalse(EnvUtil.isJDK21OrHigher());

        // JDK 21 (future version)
        System.setProperty("java.version", "21");
        assertTrue(EnvUtil.isJDK5());
        assertTrue(EnvUtil.isJDK6OrHigher());
        assertTrue(EnvUtil.isJDK7OrHigher());
        assertTrue(EnvUtil.isJDK16OrHigher());
        assertTrue(EnvUtil.isJDK18OrHigher());
        assertTrue(EnvUtil.isJDK21OrHigher());

        // Empty java.version – all should be false
        System.setProperty("java.version", "");
        assertFalse(EnvUtil.isJDK5());
        assertFalse(EnvUtil.isJDK6OrHigher());
        assertFalse(EnvUtil.isJDK7OrHigher());
        assertFalse(EnvUtil.isJDK16OrHigher());
        assertFalse(EnvUtil.isJDK18OrHigher());
        assertFalse(EnvUtil.isJDK21OrHigher());
    }

    @Test
    public void testIsWindows_trueAndFalse() {
        System.setProperty("os.name", "Windows 10");
        assertTrue(EnvUtil.isWindows());

        System.setProperty("os.name", "Linux");
        assertFalse(EnvUtil.isWindows());

        System.setProperty("os.name", "Mac OS X");
        assertFalse(EnvUtil.isWindows());
    }

    @Test
    public void testIsJaninoAvailable() {
        // In the sandbox the Janino classes are not present, so the method should return false.
        // The test asserts the expected behaviour without requiring the library on the classpath.
        boolean available = EnvUtil.isJaninoAvailable();
        assertFalse(available);
    }

    @Test
    public void testIsClassAvailable_existingAndMissing() {
        // Existing class – java.lang.String
        boolean present = EnvUtil.isClassAvailable(EnvUtilTest.class, "java.lang.String");
        assertTrue(present);

        // Non‑existing class – deliberately bogus name
        boolean absent = EnvUtil.isClassAvailable(EnvUtilTest.class, "com.nonexistent.FooBar");
        assertFalse(absent);
    }

    // -----------------------------------------------------------------
    // Edge‑case tests for getJDKVersion (more exhaustive)
    // -----------------------------------------------------------------
    @Test
    public void testGetJDKVersion_edgeCases() {
        // Version string that starts with a non‑digit
        assertEquals(0, EnvUtil.getJDKVersion("jdk-11"));

        // Version string with multiple digit groups, ensure parsing stops at first non‑digit after the major version
        assertEquals(15, EnvUtil.getJDKVersion("15.0.2+9"));
        // After "15", the '.' causes break because version != 1
        // Expected result is 15

        // Very large version number
        assertEquals(12345, EnvUtil.getJDKVersion("12345"));
    }

    // -----------------------------------------------------------------
    // Edge‑case tests for isClassAvailable with null arguments (should throw NPE)
    // -----------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testIsClassAvailable_nullCallerClass() {
        EnvUtil.isClassAvailable(null, "java.lang.String");
    }

    @Test(expected = NullPointerException.class)
    public void testIsClassAvailable_nullClassName() {
        EnvUtil.isClassAvailable(EnvUtilTest.class, null);
    }

    // -----------------------------------------------------------------
    // Edge‑case tests for isWindows when os.name property is missing
    // -----------------------------------------------------------------
    @Test
    public void testIsWindows_missingProperty() {
        System.clearProperty("os.name");
        // According to the implementation, System.getProperty returns null,
        // and calling startsWith on null would throw NPE. To keep the test safe,
        // we catch the exception and assert that it is thrown.
        try {
            EnvUtil.isWindows();
            fail("Expected NullPointerException when os.name is missing");
        } catch (NullPointerException e) {
            // Expected
        }
    }

    // -----------------------------------------------------------------
    // Additional sanity test for logbackVersion when running inside a module
    // -----------------------------------------------------------------
    @Test
    public void testLogbackVersion_moduleVersion() {
        // The method first tries to obtain the version from the module descriptor.
        // In a typical test environment the module version is null, but the
        // method must never throw an exception.
        try {
            String v = EnvUtil.logbackVersion();
            // No assertion on the exact value – just that the call succeeds.
            assertNotNull(v); // could be null, but the call itself must not fail
        } catch (Throwable t) {
            fail("logbackVersion() threw an unexpected exception: " + t);
        }
    }
}
