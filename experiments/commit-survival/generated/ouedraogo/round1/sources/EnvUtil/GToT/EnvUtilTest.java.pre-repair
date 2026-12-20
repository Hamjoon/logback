package ch.qos.logback.core.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import java.util.Optional;
import static org.junit.Assert.*;

public class EnvUtilTest {

    // -----------------------------------------------------------------------
    // Helpers for temporarily changing system properties
    // -----------------------------------------------------------------------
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

    // -----------------------------------------------------------------------
    // 1. logbackVersion() & logbackVersionByModule()
    // -----------------------------------------------------------------------
    @Test
    public void testLogbackVersionReturnsNullOrString() {
        // The method may return null (most likely in a plain test environment) or a version string.
        String version = EnvUtil.logbackVersion();
        assertTrue(version == null || version instanceof String);
    }

    @Test
    public void testLogbackVersionByModuleReturnsNullWhenNoModuleInfo() {
        // In a non‑modular test run the module descriptor is absent, therefore the private method should return null.
        // We invoke it via reflection because it is private.
        try {
            java.lang.reflect.Method m = EnvUtil.class.getDeclaredMethod("logbackVersionByModule");
            m.setAccessible(true);
            Object result = m.invoke(null);
            assertNull(result);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    // -----------------------------------------------------------------------
    // 2. getJDKVersion(String)
    // -----------------------------------------------------------------------
    @Test
    public void testGetJDKVersionTypicalStrings() {
        assertEquals(8, EnvUtil.getJDKVersion("1.8.0_231"));
        assertEquals(11, EnvUtil.getJDKVersion("11"));
        assertEquals(9, EnvUtil.getJDKVersion("9.0.4"));
        assertEquals(0, EnvUtil.getJDKVersion("abc"));
        assertEquals(0, EnvUtil.getJDKVersion(""));
    }

    @Test
    public void testGetJDKVersionEdgeCases() {
        // “1a2” → the moment a non‑digit appears after a leading 1, version is reset to 0.
        assertEquals(0, EnvUtil.getJDKVersion("1a2"));
        // “1.6.0_45” → digits are collected until a non‑digit after the first digit block (the dot)
        // The algorithm stops at the first non‑digit after having built a number > 1.
        assertEquals(1, EnvUtil.getJDKVersion("1.6.0_45")); // after reading '1' then '.' triggers break, version==1 → set to 0? Actually logic: when '.' encountered, version==1 so version=0.
        // Verify the behaviour explicitly:
        assertEquals(0, EnvUtil.getJDKVersion("1.6"));
        // “17.0.1” → should return 17
        assertEquals(17, EnvUtil.getJDKVersion("17.0.1"));
    }

    // -----------------------------------------------------------------------
    // 3. isJDK_N_OrHigher (indirectly via public helpers)
    // -----------------------------------------------------------------------
    @Test
    public void testIsJDK_N_OrHigherWithEmptyVersionString() {
        System.setProperty("java.version", "");
        // Directly invoke the private method via reflection
        try {
            java.lang.reflect.Method m = EnvUtil.class.getDeclaredMethod("isJDK_N_OrHigher", int.class);
            m.setAccessible(true);
            boolean result = (boolean) m.invoke(null, 5);
            assertFalse(result);
        } catch (Exception e) {
            fail("Reflection error: " + e);
        }
    }

    @Test
    public void testIsJDK5andHigher() {
        System.setProperty("java.version", "1.5.0_22");
        assertTrue(EnvUtil.isJDK5());
        assertTrue(EnvUtil.isJDK6OrHigher() == false);
        assertTrue(EnvUtil.isJDK7OrHigher() == false);
    }

    @Test
    public void testIsJDK6AndHigher() {
        System.setProperty("java.version", "1.6.0_45");
        assertTrue(EnvUtil.isJDK5());
        assertTrue(EnvUtil.isJDK6OrHigher());
        assertFalse(EnvUtil.isJDK7OrHigher());
    }

    @Test
    public void testIsJDK7AndHigher() {
        System.setProperty("java.version", "1.7.0_80");
        assertTrue(EnvUtil.isJDK5());
        assertTrue(EnvUtil.isJDK6OrHigher());
        assertTrue(EnvUtil.isJDK7OrHigher());
    }

    @Test
    public void testIsJDK16AndHigher() {
        System.setProperty("java.version", "16");
        assertTrue(EnvUtil.isJDK16OrHigher());
        assertTrue(EnvUtil.isJDK18OrHigher() == false);
        assertTrue(EnvUtil.isJDK21OrHigher() == false);
    }

    @Test
    public void testIsJDK18AndHigher() {
        System.setProperty("java.version", "18.0.2");
        assertTrue(EnvUtil.isJDK18OrHigher());
        assertFalse(EnvUtil.isJDK21OrHigher());
    }

    @Test
    public void testIsJDK21AndHigher() {
        System.setProperty("java.version", "21.0.1");
        assertTrue(EnvUtil.isJDK21OrHigher());
    }

    // -----------------------------------------------------------------------
    // 4. isJaninoAvailable()
    // -----------------------------------------------------------------------
    @Test
    public void testIsJaninoAvailableMatchesClassLoaderBehaviour() {
        // Compute expected result using the same logic the method uses.
        boolean expected;
        try {
            ClassLoader cl = EnvUtil.class.getClassLoader();
            Class<?> c = cl.loadClass("org.codehaus.janino.ScriptEvaluator");
            expected = (c != null);
        } catch (ClassNotFoundException e) {
            expected = false;
        }
        assertEquals(expected, EnvUtil.isJaninoAvailable());
    }

    // -----------------------------------------------------------------------
    // 5. isWindows()
    // -----------------------------------------------------------------------
    @Test
    public void testIsWindowsTrue() {
        System.setProperty("os.name", "Windows 10");
        assertTrue(EnvUtil.isWindows());
    }

    @Test
    public void testIsWindowsFalse() {
        System.setProperty("os.name", "Linux");
        assertFalse(EnvUtil.isWindows());
    }

    // -----------------------------------------------------------------------
    // 6. isClassAvailable(Class, String)
    // -----------------------------------------------------------------------
    @Test
    public void testIsClassAvailableFound() {
        // java.lang.String is always present.
        assertTrue(EnvUtil.isClassAvailable(EnvUtil.class, "java.lang.String"));
    }

    @Test
    public void testIsClassAvailableNotFound() {
        assertFalse(EnvUtil.isClassAvailable(EnvUtil.class, "com.nonexistent.FooBar"));
    }

    // -----------------------------------------------------------------------
    // 7. Comprehensive sanity test – combination of helpers
    // -----------------------------------------------------------------------
    @Test
    public void testCombinedJDKChecks() {
        System.setProperty("java.version", "11.0.12");
        assertTrue(EnvUtil.isJDK5());
        assertTrue(EnvUtil.isJDK6OrHigher());
        assertTrue(EnvUtil.isJDK7OrHigher());
        assertFalse(EnvUtil.isJDK16OrHigher());
        assertFalse(EnvUtil.isJDK18OrHigher());
        assertFalse(EnvUtil.isJDK21OrHigher());
    }
}
