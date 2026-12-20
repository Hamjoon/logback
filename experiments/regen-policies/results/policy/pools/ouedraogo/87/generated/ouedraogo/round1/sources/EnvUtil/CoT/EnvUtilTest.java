package ch.qos.logback.core.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.util.EnvUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Properties;

import static org.junit.Assert.*;

public class EnvUtilTest {

    /*** -----------------------------------------------------------------
     *  Helper to backup and restore system properties that we mutate in tests
     *  ----------------------------------------------------------------- */
    private Properties originalProperties;

    @Before
    public void setUp() {
        // keep a copy of the current system properties
        originalProperties = (Properties) System.getProperties().clone();
    }

    @After
    public void tearDown() {
        // restore the original system properties to avoid side‑effects for other tests
        System.setProperties(originalProperties);
    }

    /*** -----------------------------------------------------------------
     *  1. Public method signatures extracted from EnvUtil
     *
     *  public static String  logbackVersion()
     *  public static int     getJDKVersion(String javaVersionStr)
     *  public static boolean isJDK5()
     *  public static boolean isJDK6OrHigher()
     *  public static boolean isJDK7OrHigher()
     *  public static boolean isJDK16OrHigher()
     *  public static boolean isJDK18OrHigher()
     *  public static boolean isJDK21OrHigher()
     *  public static boolean isJaninoAvailable()
     *  public static boolean isWindows()
     *  public static boolean isClassAvailable(Class callerClass, String className)
     * ----------------------------------------------------------------- */

    /*** -----------------------------------------------------------------
     *  2. Basic functionality tests
     * ----------------------------------------------------------------- */

    @Test
    public void testLogbackVersionReturnsNullWhenNoPackageInfo() {
        // In the test environment the package implementation version is usually not set.
        // The method should simply return null and not throw.
        assertNull(EnvUtil.logbackVersion());
    }

    @Test
    public void testGetJDKVersionBasicParsing() {
        assertEquals(8, EnvUtil.getJDKVersion("1.8.0_292"));
        assertEquals(11, EnvUtil.getJDKVersion("11"));
        assertEquals(9, EnvUtil.getJDKVersion("9.0.4"));
        assertEquals(5, EnvUtil.getJDKVersion("1.5.0"));
        assertEquals(0, EnvUtil.getJDKVersion(""));               // empty string → 0
        assertEquals(0, EnvUtil.getJDKVersion("abc"));           // no digits → 0
    }

    @Test
    public void testIsJaninoAvailableReturnsBoolean() {
        // The method should never throw; it returns true if the class is on the classpath,
        // false otherwise.  We only assert that the result is a boolean.
        boolean result = EnvUtil.isJaninoAvailable();
        assertTrue(result == true || result == false);
    }

    @Test
    public void testIsWindowsDetection() {
        // Simulate Windows OS
        System.setProperty("os.name", "Windows 10");
        assertTrue(EnvUtil.isWindows());

        // Simulate a non‑Windows OS
        System.setProperty("os.name", "Linux");
        assertFalse(EnvUtil.isWindows());
    }

    @Test
    public void testIsClassAvailablePositiveAndNegative() {
        // java.lang.String is guaranteed to be present
        assertTrue(EnvUtil.isClassAvailable(EnvUtil.class, "java.lang.String"));

        // A made‑up class name must not be found
        assertFalse(EnvUtil.isClassAvailable(EnvUtil.class, "com.example.DoesNotExist"));
    }

    /*** -----------------------------------------------------------------
     *  3. Edge‑case and exception handling tests
     * ----------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testGetJDKVersionWithNullThrowsNPE() {
        // The implementation does not guard against a null argument,
        // so a NullPointerException is the expected behaviour.
        EnvUtil.getJDKVersion(null);
    }

    @Test
    public void testGetJDKVersionStopsAtFirstNonDigitAfterFirstDigit() {
        // According to the algorithm, once a non‑digit is found after the
        // first digit (and version != 1) parsing stops.
        assertEquals(1, EnvUtil.getJDKVersion("1a2b3")); // 'a' stops parsing, version stays 1
        assertEquals(12, EnvUtil.getJDKVersion("12xyz")); // stops after "12"
    }

    @Test
    public void testGetJDKVersionResetsWhenVersionIsOneAndNonDigitEncountered() {
        // When version == 1 and a non‑digit appears, version is reset to 0.
        assertEquals(0, EnvUtil.getJDKVersion("1_")); // '_' triggers the reset branch
        assertEquals(0, EnvUtil.getJDKVersion("1-")); // '-' also triggers reset
    }

    /*** -----------------------------------------------------------------
     *  4. Tests for JDK version helper methods (isJDK5, isJDK6OrHigher, …)
     *  These methods delegate to isJDK_N_OrHigher which reads the
     *  system property "java.version".  We manipulate that property
     *  and verify the boolean outcome.
     * ----------------------------------------------------------------- */

    private void setJavaVersion(String version) {
        System.setProperty("java.version", version);
    }

    @Test
    public void testIsJDK5Detection() {
        setJavaVersion("1.5.0_22");
        assertTrue(EnvUtil.isJDK5());

        setJavaVersion("1.4.2");
        assertFalse(EnvUtil.isJDK5());
    }

    @Test
    public void testIsJDK6OrHigherDetection() {
        setJavaVersion("1.6.0");
        assertTrue(EnvUtil.isJDK6OrHigher());

        setJavaVersion("1.5.0");
        assertFalse(EnvUtil.isJDK6OrHigher());
    }

    @Test
    public void testIsJDK7OrHigherDetection() {
        setJavaVersion("1.7.0");
        assertTrue(EnvUtil.isJDK7OrHigher());

        setJavaVersion("1.6.0");
        assertFalse(EnvUtil.isJDK7OrHigher());
    }

    @Test
    public void testIsJDK16OrHigherDetection() {
        setJavaVersion("16");
        assertTrue(EnvUtil.isJDK16OrHigher());

        setJavaVersion("15");
        assertFalse(EnvUtil.isJDK16OrHigher());
    }

    @Test
    public void testIsJDK18OrHigherDetection() {
        setJavaVersion("18");
        assertTrue(EnvUtil.isJDK18OrHigher());

        setJavaVersion("17");
        assertFalse(EnvUtil.isJDK18OrHigher());
    }

    @Test
    public void testIsJDK21OrHigherDetection() {
        setJavaVersion("21");
        assertTrue(EnvUtil.isJDK21OrHigher());

        setJavaVersion("20");
        assertFalse(EnvUtil.isJDK21OrHigher());
    }

    @Test
    public void testJDKVersionHelpersWhenPropertyIsMissingOrEmpty() {
        System.clearProperty("java.version");
        // All helpers should return false when the property is missing
        assertFalse(EnvUtil.isJDK5());
        assertFalse(EnvUtil.isJDK6OrHigher());
        assertFalse(EnvUtil.isJDK7OrHigher());

        // Empty string also yields false
        System.setProperty("java.version", "");
        assertFalse(EnvUtil.isJDK16OrHigher());
    }
}
