package ch.qos.logback.core.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class EnvUtilTest {

    // backup of system properties that we will modify
    private Map<String, String> originalProperties = new HashMap<>();

    @Before
    public void backupSystemProperties() {
        // we only care about the two properties used by EnvUtil
        backup("java.version");
        backup("os.name");
    }

    @After
    public void restoreSystemProperties() {
        // restore to original values (or clear if not originally set)
        restore("java.version");
        restore("os.name");
    }

    private void backup(String key) {
        String value = System.getProperty(key);
        if (value != null) {
            originalProperties.put(key, value);
        } else {
            originalProperties.put(key, null);
        }
    }

    private void restore(String key) {
        String original = originalProperties.get(key);
        if (original == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, original);
        }
    }

    /* -------------------------------------------------------------
     * Tests for getJDKVersion
     * ------------------------------------------------------------- */
    @Test
    public void testGetJDKVersion_normalVersionString() {
        // typical version strings
        assertEquals(8, EnvUtil.getJDKVersion("1.8.0_261"));
        assertEquals(11, EnvUtil.getJDKVersion("11.0.9"));
        assertEquals(17, EnvUtil.getJDKVersion("17"));
        assertEquals(21, EnvUtil.getJDKVersion("21.0.1"));
    }

    @Test
    public void testGetJDKVersion_edgeCases() {
        // empty string → 0
        assertEquals(0, EnvUtil.getJDKVersion(""));
        // no digits at all
        assertEquals(0, EnvUtil.getJDKVersion("abc"));
        // digits followed by letters (should stop at first non‑digit after a non‑leading digit)
        assertEquals(9, EnvUtil.getJDKVersion("9b"));
        // version starting with 1 followed by non‑digit → resets to 0
        assertEquals(0, EnvUtil.getJDKVersion("1beta"));
    }

    /* -------------------------------------------------------------
     * Tests for isJDK_N_OrHigher (indirectly via public helpers)
     * ------------------------------------------------------------- */
    @Test
    public void testIsJDK5AndHigher_trueForModernJDK() {
        System.setProperty("java.version", "1.8.0_292"); // resolves to 8
        assertTrue(EnvUtil.isJDK5());
        assertTrue(EnvUtil.isJDK6OrHigher());
        assertTrue(EnvUtil.isJDK7OrHigher());
        assertFalse(EnvUtil.isJDK16OrHigher());
        assertFalse(EnvUtil.isJDK18OrHigher());
        assertFalse(EnvUtil.isJDK21OrHigher());
    }

    @Test
    public void testIsJDK_N_OrHigher_falseWhenVersionMissingOrZero() {
        // empty property → all checks false
        System.setProperty("java.version", "");
        assertFalse(EnvUtil.isJDK5());
        assertFalse(EnvUtil.isJDK6OrHigher());

        // malformed version that yields 0
        System.setProperty("java.version", "abc");
        assertFalse(EnvUtil.isJDK5());
    }

    @Test
    public void testIsJDK_N_OrHigher_boundaryCases() {
        // version 5 exactly
        System.setProperty("java.version", "5");
        assertTrue(EnvUtil.isJDK5());
        assertFalse(EnvUtil.isJDK6OrHigher());

        // version 6 exact
        System.setProperty("java.version", "6");
        assertTrue(EnvUtil.isJDK5());
        assertTrue(EnvUtil.isJDK6OrHigher());
        assertFalse(EnvUtil.isJDK7OrHigher());

        // version 16 exact
        System.setProperty("java.version", "16");
        assertTrue(EnvUtil.isJDK16OrHigher());
        assertFalse(EnvUtil.isJDK18OrHigher());
    }

    /* -------------------------------------------------------------
     * Tests for isWindows()
     * ------------------------------------------------------------- */
    @Test
    public void testIsWindows_trueWhenOsNameStartsWithWindows() {
        System.setProperty("os.name", "Windows 10");
        assertTrue(EnvUtil.isWindows());
    }

    @Test
    public void testIsWindows_falseForOtherOs() {
        System.setProperty("os.name", "Linux");
        assertFalse(EnvUtil.isWindows());

        System.setProperty("os.name", "Mac OS X");
        assertFalse(EnvUtil.isWindows());
    }

    /* -------------------------------------------------------------
     * Tests for isClassAvailable()
     * ------------------------------------------------------------- */
    @Test
    public void testIsClassAvailable_existingClass() {
        // java.lang.String is guaranteed to be on the classpath
        assertTrue(EnvUtil.isClassAvailable(EnvUtil.class, "java.lang.String"));
    }

    @Test
    public void testIsClassAvailable_nonExistingClass() {
        assertFalse(EnvUtil.isClassAvailable(EnvUtil.class, "non.existent.FooBar"));
    }

    /* -------------------------------------------------------------
     * Tests for isJaninoAvailable()
     * ------------------------------------------------------------- */
    @Test
    public void testIsJaninoAvailable_returnsFalseWhenClassMissing() {
        // In the test environment the Janino library is not present,
        // so the method should safely return false.
        assertFalse(EnvUtil.isJaninoAvailable());
    }

    /* -------------------------------------------------------------
     * Tests for logbackVersion()
     * ------------------------------------------------------------- */
    @Test
    public void testLogbackVersion_returnsNullWhenNoMetadata() throws Exception {
        // The test jar typically has no Implementation-Version manifest entry,
        // and the module descriptor does not expose a version.
        // Hence the method should return null.
        String version = EnvUtil.logbackVersion();
        assertNull(version);
    }

    // Optional: invoke the private logbackVersionByModule() via reflection to ensure
    // it does not throw and returns null in this environment.
    @Test
    public void testLogbackVersionByModule_privateMethod() throws Exception {
        Method m = EnvUtil.class.getDeclaredMethod("logbackVersionByModule");
        m.setAccessible(true);
        Object result = m.invoke(null);
        assertNull(result);
    }
}
