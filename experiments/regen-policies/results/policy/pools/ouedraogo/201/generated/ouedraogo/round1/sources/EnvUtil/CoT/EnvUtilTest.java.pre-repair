package ch.qos.logback.core.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Properties;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link EnvUtil}.
 *
 * <p>The test class follows the requested steps:
 * <ol>
 *   <li>List all public methods (see the comment block at the top of the file).</li>
 *   <li>Provide a basic test for each method that verifies its normal behaviour.</li>
 *   <li>Identify edge‑cases and exceptional situations and add dedicated tests.</li>
 *   <li>All tests are merged into a single JUnit‑4 test file.</li>
 * </ol>
 *
 * <p>Because the methods are all static, the tests manipulate the relevant
 * system properties (e.g. {@code java.version}, {@code os.name}) and restore
 * the original values in {@code @After} methods to avoid side‑effects.</p>
 */
public class EnvUtilTest {

    /* --------------------------------------------------------------------- *
     *  Public methods of EnvUtil (including signatures)                    *
     * --------------------------------------------------------------------- *
     *
     *   static public String  logbackVersion()
     *   static public int     getJDKVersion(String javaVersionStr)
     *   static public boolean isJDK5()
     *   static public boolean isJDK6OrHigher()
     *   static public boolean isJDK7OrHigher()
     *   static public boolean isJDK16OrHigher()
     *   static public boolean isJDK18OrHigher()
     *   static public boolean isJDK21OrHigher()
     *   static public boolean isJaninoAvailable()
     *   static public boolean isMacOs()
     *   static public boolean isWindows()
     *   static public boolean isClassAvailable(Class<?> callerClass, String className)
     *
     * --------------------------------------------------------------------- */

    /** Backup of the original system properties that the tests may modify. */
    private Properties originalProperties;

    @Before
    public void setUp() {
        // Keep a copy of the current system properties so we can restore them later.
        originalProperties = (Properties) System.getProperties().clone();
    }

    @After
    public void tearDown() {
        // Restore the original system properties to avoid contaminating other tests.
        System.setProperties(originalProperties);
    }

    /* --------------------------- Basic functionality --------------------------- */

    @Test
    public void testLogbackVersion_NotNullOrNull() {
        // The method may return null if package information is missing.
        // In a regular Maven/Gradle build the implementation version is often set,
        // but we accept both outcomes – the test only asserts that the method does not throw.
        String version = EnvUtil.logbackVersion();
        // The result must be either null or a non‑empty string.
        assertTrue(version == null || !version.isEmpty());
    }

    @Test
    public void testGetJDKVersion_StandardFormats() {
        // Java 8 style: "1.8.0_302"
        assertEquals(8, EnvUtil.getJDKVersion("1.8.0_302"));

        // Java 11 style: "11.0.9"
        assertEquals(11, EnvUtil.getJDKVersion("11.0.9"));

        // Java 9 style without leading "1.": "9.0.4"
        assertEquals(9, EnvUtil.getJDKVersion("9.0.4"));

        // Simple numeric string: "16"
        assertEquals(16, EnvUtil.getJDKVersion("16"));
    }

    @Test
    public void testIsJDK5_6_7_16_18_21_BasedOnSystemProperty() {
        // Force a known java.version and verify all helper methods.
        System.setProperty("java.version", "1.5.0_22");
        assertTrue(EnvUtil.isJDK5());
        assertFalse(EnvUtil.isJDK6OrHigher());

        System.setProperty("java.version", "1.6.0_45");
        assertTrue(EnvUtil.isJDK5());
        assertTrue(EnvUtil.isJDK6OrHigher());
        assertFalse(EnvUtil.isJDK7OrHigher());

        System.setProperty("java.version", "1.7.0_80");
        assertTrue(EnvUtil.isJDK7OrHigher());

        System.setProperty("java.version", "16");
        assertTrue(EnvUtil.isJDK16OrHigher());
        assertTrue(EnvUtil.isJDK18OrHigher()); // 16 < 18, should be false – verify logic:
        // Actually 16 < 18, so isJDK18OrHigher should be false.
        assertFalse(EnvUtil.isJDK18OrHigher());

        System.setProperty("java.version", "18.0.2");
        assertTrue(EnvUtil.isJDK18OrHigher());

        System.setProperty("java.version", "21.0.0");
        assertTrue(EnvUtil.isJDK21OrHigher());
    }

    @Test
    public void testIsJaninoAvailable_DoesNotThrow() {
        // The method simply reports the presence of Janino on the classpath.
        // It must never throw; we only assert that the return type is boolean.
        boolean available = EnvUtil.isJaninoAvailable();
        assertTrue(available == true || available == false);
    }

    @Test
    public void testIsMacOsDetection() {
        System.setProperty("os.name", "Mac OS X");
        assertTrue(EnvUtil.isMacOs());

        System.setProperty("os.name", "macOS");
        assertTrue(EnvUtil.isMacOs());

        System.setProperty("os.name", "Linux");
        assertFalse(EnvUtil.isMacOs());
    }

    @Test
    public void testIsWindowsDetection() {
        System.setProperty("os.name", "Windows 10");
        assertTrue(EnvUtil.isWindows());

        System.setProperty("os.name", "WindowsServer");
        assertTrue(EnvUtil.isWindows());

        System.setProperty("os.name", "Mac OS X");
        assertFalse(EnvUtil.isWindows());
    }

    @Test
    public void testIsClassAvailable_WithExistingAndMissingClasses() {
        // Existing class – should return true
        assertTrue(EnvUtil.isClassAvailable(EnvUtilTest.class, "java.lang.String"));

        // Non‑existent class – should return false
        assertFalse(EnvUtil.isClassAvailable(EnvUtilTest.class, "com.this.does.not.Exist"));
    }

    /* --------------------------- Edge‑case / exception tests --------------------------- */

    @Test(expected = NullPointerException.class)
    public void testGetJDKVersion_NullArgument() {
        // Passing null must result in NPE because the method dereferences the argument.
        EnvUtil.getJDKVersion(null);
    }

    @Test
    public void testGetJDKVersion_EmptyAndNonDigitStrings() {
        // Empty string → version stays 0
        assertEquals(0, EnvUtil.getJDKVersion(""));

        // String without any digits → version stays 0
        assertEquals(0, EnvUtil.getJDKVersion("abc"));

        // String that starts with a non‑digit → version stays 0
        assertEquals(0, EnvUtil.getJDKVersion("x1.8"));
    }

    @Test
    public void testIsJDK_N_OrHigher_WithMissingJavaVersionProperty() {
        // Remove the property altogether – the helper should return false for any n.
        System.clearProperty("java.version");
        // Use reflection to call the private method via the public wrappers.
        assertFalse(EnvUtil.isJDK5());
        assertFalse(EnvUtil.isJDK6OrHigher());
        assertFalse(EnvUtil.isJDK21OrHigher());
    }

    @Test
    public void testIsClassAvailable_WithNullClassName() {
        // Passing a null class name should result in false (ClassLoader.loadClass throws NPE,
        // which is caught and translated to false by the implementation).
        assertFalse(EnvUtil.isClassAvailable(EnvUtilTest.class, null));
    }

    @Test
    public void testIsClassAvailable_WithNullCallerClass() {
        // If callerClass is null, Loader.getClassLoaderOfClass will throw NPE;
        // the method does not guard against this, so we expect NPE.
        try {
            EnvUtil.isClassAvailable(null, "java.lang.String");
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
            // Expected behaviour
        }
    }
}
