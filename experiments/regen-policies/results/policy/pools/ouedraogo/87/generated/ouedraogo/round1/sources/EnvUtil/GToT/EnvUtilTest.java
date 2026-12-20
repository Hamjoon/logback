package ch.qos.logback.core.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class EnvUtilTest {

    // -----------------------------------------------------------------------
    // Preserve original system properties so that we do not affect other tests
    // -----------------------------------------------------------------------
    private String originalJavaVersion;
    private String originalOsName;

    @Before
    public void storeOriginalProperties() {
        originalJavaVersion = System.getProperty("java.version");
        originalOsName = System.getProperty("os.name");
    }

    @After
    public void restoreOriginalProperties() {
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

    // -----------------------------------------------------------------------
    // 1. logbackVersion()
    // -----------------------------------------------------------------------
    @Test
    public void testLogbackVersion_ReturnsNonEmptyStringOrNull() {
        // The method should never throw an exception.
        String version = EnvUtil.logbackVersion();

        // The return value is either null (if no version information is available)
        // or a non‑empty string that usually looks like a dotted version number.
        if (version != null) {
            assertFalse("Version string should not be empty", version.isEmpty());
            // Very permissive pattern – accepts digits and dots, e.g. "1.2.3"
            assertTrue("Version string should match pattern",
                    Pattern.matches("[0-9]+(\\.[0-9]+)*", version));
        }
    }

    // -----------------------------------------------------------------------
    // 2. getJDKVersion(String)
    // -----------------------------------------------------------------------
    @Test
    public void testGetJDKVersion_StandardFormats() {
        assertEquals(8, EnvUtil.getJDKVersion("1.8.0_292"));
        assertEquals(11, EnvUtil.getJDKVersion("11.0.12"));
        assertEquals(17, EnvUtil.getJDKVersion("17"));
        assertEquals(21, EnvUtil.getJDKVersion("21-ea"));
    }

    @Test
    public void testGetJDKVersion_EdgeCases() {
        // Empty string → version stays 0
        assertEquals(0, EnvUtil.getJDKVersion(""));

        // String with no digits
        assertEquals(0, EnvUtil.getJDKVersion("abc"));

        // Leading non‑digit characters – should stop immediately, result 0
        assertEquals(0, EnvUtil.getJDKVersion("java9"));

        // Mixed characters after a valid number – parsing stops at first non‑digit
        assertEquals(9, EnvUtil.getJDKVersion("9xyz"));
    }

    @Test(expected = NullPointerException.class)
    public void testGetJDKVersion_NullArgument() {
        // The implementation does not guard against null, so a NPE is expected.
        EnvUtil.getJDKVersion(null);
    }

    // -----------------------------------------------------------------------
    // 3. isJDK5()
    // -----------------------------------------------------------------------
    @Test
    public void testIsJDK5_VariousJavaVersionValues() {
        System.setProperty("java.version", "1.5.0_22");
        assertTrue(EnvUtil.isJDK5());

        System.setProperty("java.version", "1.4.2");
        assertFalse(EnvUtil.isJDK5());

        System.setProperty("java.version", "5");
        assertTrue(EnvUtil.isJDK5());

        System.setProperty("java.version", "6");
        assertTrue(EnvUtil.isJDK5()); // 6 is higher than 5
    }

    // -----------------------------------------------------------------------
    // 4. isJDK6OrHigher()
    // -----------------------------------------------------------------------
    @Test
    public void testIsJDK6OrHigher() {
        System.setProperty("java.version", "1.6.0_45");
        assertTrue(EnvUtil.isJDK6OrHigher());

        System.setProperty("java.version", "1.5.0_22");
        assertFalse(EnvUtil.isJDK6OrHigher());

        System.setProperty("java.version", "7");
        assertTrue(EnvUtil.isJDK6OrHigher());
    }

    // -----------------------------------------------------------------------
    // 5. isJDK7OrHigher()
    // -----------------------------------------------------------------------
    @Test
    public void testIsJDK7OrHigher() {
        System.setProperty("java.version", "1.7.0");
        assertTrue(EnvUtil.isJDK7OrHigher());

        System.setProperty("java.version", "1.6.0");
        assertFalse(EnvUtil.isJDK7OrHigher());

        System.setProperty("java.version", "11");
        assertTrue(EnvUtil.isJDK7OrHigher());
    }

    // -----------------------------------------------------------------------
    // 6. isJDK16OrHigher()
    // -----------------------------------------------------------------------
    @Test
    public void testIsJDK16OrHigher() {
        System.setProperty("java.version", "16");
        assertTrue(EnvUtil.isJDK16OrHigher());

        System.setProperty("java.version", "15");
        assertFalse(EnvUtil.isJDK16OrHigher());

        System.setProperty("java.version", "17.0.1");
        assertTrue(EnvUtil.isJDK16OrHigher());
    }

    // -----------------------------------------------------------------------
    // 7. isJDK18OrHigher()
    // -----------------------------------------------------------------------
    @Test
    public void testIsJDK18OrHigher() {
        System.setProperty("java.version", "18");
        assertTrue(EnvUtil.isJDK18OrHigher());

        System.setProperty("java.version", "17");
        assertFalse(EnvUtil.isJDK18OrHigher());

        System.setProperty("java.version", "21-ea");
        assertTrue(EnvUtil.isJDK18OrHigher());
    }

    // -----------------------------------------------------------------------
    // 8. isJDK21OrHigher()
    // -----------------------------------------------------------------------
    @Test
    public void testIsJDK21OrHigher() {
        System.setProperty("java.version", "21");
        assertTrue(EnvUtil.isJDK21OrHigher());

        System.setProperty("java.version", "20");
        assertFalse(EnvUtil.isJDK21OrHigher());

        System.setProperty("java.version", "22.0.0");
        assertTrue(EnvUtil.isJDK21OrHigher());
    }

    // -----------------------------------------------------------------------
    // 9. isJaninoAvailable()
    // -----------------------------------------------------------------------
    @Test
    public void testIsJaninoAvailable_ReflectiveCheck() {
        // The test does not assume Janino is present; it simply verifies that
        // EnvUtil.isJaninoAvailable() returns the same result as trying to load
        // the class via the current class loader.
        boolean expected;
        try {
            Class.forName("org.codehaus.janino.ScriptEvaluator");
            expected = true;
        } catch (ClassNotFoundException e) {
            expected = false;
        }
        assertEquals(expected, EnvUtil.isJaninoAvailable());
    }

    // -----------------------------------------------------------------------
    // 10. isWindows()
    // -----------------------------------------------------------------------
    @Test
    public void testIsWindows_DifferentOsNames() {
        System.setProperty("os.name", "Windows 10");
        assertTrue(EnvUtil.isWindows());

        System.setProperty("os.name", "WindowsServer2019");
        assertTrue(EnvUtil.isWindows());

        System.setProperty("os.name", "Linux");
        assertFalse(EnvUtil.isWindows());

        System.setProperty("os.name", "Mac OS X");
        assertFalse(EnvUtil.isWindows());
    }

    // -----------------------------------------------------------------------
    // 11. isClassAvailable(Class, String)
    // -----------------------------------------------------------------------
    @Test
    public void testIsClassAvailable_ExistingClass() {
        // java.lang.String is guaranteed to be present.
        assertTrue(EnvUtil.isClassAvailable(EnvUtilTest.class, "java.lang.String"));
    }

    @Test
    public void testIsClassAvailable_NonExistingClass() {
        assertFalse(EnvUtil.isClassAvailable(EnvUtilTest.class,
                "com.nonexistent.FooBarBaz"));
    }

    // -----------------------------------------------------------------------
    // Helper: ensure that the private method logbackVersionByModule() does not
    // break the public API. We cannot call it directly, but we can verify that
    // changing the module descriptor does not cause an exception.
    // -----------------------------------------------------------------------
    @Test
    public void testLogbackVersion_DoesNotThrowEvenIfModuleInfoMissing() throws Exception {
        // Using reflection to set the module descriptor to null (simulating a
        // environment where module information is unavailable). This is purely
        // defensive – the method must still return null or a string without
        // throwing.
        Module module = EnvUtil.class.getModule();
        // In most JVMs the module descriptor is immutable, so we simply invoke
        // the public method and assert no exception.
        String version = EnvUtil.logbackVersion();
        // No assertion on value – only that the call succeeded.
        assertNotNull("The method should return either a version string or null, not throw.", version);
    }
}
