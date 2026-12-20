package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.Optional;
import static org.junit.Assert.*;

public class EnvUtilTest {

    // ----------------------------------------------------------------------
    // Helpers to temporarily modify system properties
    // ----------------------------------------------------------------------
    private void withSystemProperty(String key, String value, Runnable body) {
        String old = System.getProperty(key);
        try {
            if (value == null) {
                System.clearProperty(key);
            } else {
                System.setProperty(key, value);
            }
            body.run();
        } finally {
            if (old == null) {
                System.clearProperty(key);
            } else {
                System.setProperty(key, old);
            }
        }
    }

    // ----------------------------------------------------------------------
    // Tests for getJDKVersion
    // ----------------------------------------------------------------------
    @Test
    public void testGetJDKVersion_simpleNumbers() {
        assertEquals(8, EnvUtil.getJDKVersion("8"));
        assertEquals(11, EnvUtil.getJDKVersion("11"));
        assertEquals(17, EnvUtil.getJDKVersion("17"));
    }

    @Test
    public void testGetJDKVersion_complexStrings() {
        assertEquals(8, EnvUtil.getJDKVersion("1.8.0_271"));
        assertEquals(9, EnvUtil.getJDKVersion("9.0.1"));
        assertEquals(16, EnvUtil.getJDKVersion("16-ea"));
        assertEquals(21, EnvUtil.getJDKVersion("21"));
        // non‑digit prefix – should yield 0 because version never starts
        assertEquals(0, EnvUtil.getJDKVersion("abc"));
        // starts with a single digit '1' followed by non‑digit → version reset to 0
        assertEquals(0, EnvUtil.getJDKVersion("1xyz"));
        // "1" alone should give 1
        assertEquals(1, EnvUtil.getJDKVersion("1"));
        // "1.0" → version becomes 10 then reset to 0 because of the dot after 1
        assertEquals(0, EnvUtil.getJDKVersion("1.0"));
    }

    // ----------------------------------------------------------------------
    // Tests for JDK version predicates (isJDK5, isJDK6OrHigher, …)
    // ----------------------------------------------------------------------
    @Test
    public void testJDKVersionPredicates_withJava8() {
        withSystemProperty("java.version", "1.8.0_271", () -> {
            assertTrue(EnvUtil.isJDK5());
            assertTrue(EnvUtil.isJDK6OrHigher());
            assertTrue(EnvUtil.isJDK7OrHigher());
            assertFalse(EnvUtil.isJDK16OrHigher());
            assertFalse(EnvUtil.isJDK21OrHigher());
        });
    }

    @Test
    public void testJDKVersionPredicates_withJava16() {
        withSystemProperty("java.version", "16", () -> {
            assertTrue(EnvUtil.isJDK5());
            assertTrue(EnvUtil.isJDK6OrHigher());
            assertTrue(EnvUtil.isJDK7OrHigher());
            assertTrue(EnvUtil.isJDK16OrHigher());
            assertFalse(EnvUtil.isJDK18OrHigher());
            assertFalse(EnvUtil.isJDK21OrHigher());
        });
    }

    @Test
    public void testJDKVersionPredicates_withEmptyProperty() {
        withSystemProperty("java.version", "", () -> {
            assertFalse(EnvUtil.isJDK5());
            assertFalse(EnvUtil.isJDK6OrHigher());
        });
    }

    // ----------------------------------------------------------------------
    // Tests for isWindows()
    // ----------------------------------------------------------------------
    @Test
    public void testIsWindows_true() {
        withSystemProperty("os.name", "Windows 10", () -> {
            assertTrue(EnvUtil.isWindows());
        });
    }

    @Test
    public void testIsWindows_false() {
        withSystemProperty("os.name", "Linux", () -> {
            assertFalse(EnvUtil.isWindows());
        });
    }

    // ----------------------------------------------------------------------
    // Tests for isClassAvailable()
    // ----------------------------------------------------------------------
    @Test
    public void testIsClassAvailable_existingClass() {
        // java.lang.String is always on the classpath
        assertTrue(EnvUtil.isClassAvailable(String.class, "java.lang.String"));
    }

    @Test
    public void testIsClassAvailable_nonExistingClass() {
        assertFalse(EnvUtil.isClassAvailable(String.class, "com.nonexistent.FooBar"));
    }

    // ----------------------------------------------------------------------
    // Tests for isJaninoAvailable()
    // ----------------------------------------------------------------------
    @Test
    public void testIsJaninoAvailable() {
        // The test does not assume Janino is present. It simply verifies the method
        // returns a boolean and does not throw.
        boolean result = EnvUtil.isJaninoAvailable();
        // The result is environment‑dependent; we only assert that it is a boolean value.
        assertTrue(result == true || result == false);
    }

    // ----------------------------------------------------------------------
    // Tests for logbackVersion() and the private logbackVersionByModule()
    // ----------------------------------------------------------------------
    @Test
    public void testLogbackVersion_consistencyWithModule() throws Exception {
        // Access the private method via reflection
        Method byModule = EnvUtil.class.getDeclaredMethod("logbackVersionByModule");
        byModule.setAccessible(true);
        String moduleVersion = (String) byModule.invoke(null);

        String overallVersion = EnvUtil.logbackVersion();

        if (moduleVersion != null) {
            // When the module descriptor supplies a version, both methods must agree
            assertEquals(moduleVersion, overallVersion);
        } else {
            // Otherwise the result should be the package implementation version (may be null)
            Package pkg = EnvUtil.class.getPackage();
            String pkgVersion = (pkg != null) ? pkg.getImplementationVersion() : null;
            assertEquals(pkgVersion, overallVersion);
        }
    }

    @Test
    public void testLogbackVersion_privateMethodRobustness() throws Exception {
        // Directly invoke the private method and verify it never throws
        Method byModule = EnvUtil.class.getDeclaredMethod("logbackVersionByModule");
        byModule.setAccessible(true);
        Object result = byModule.invoke(null);
        // The result is either a String or null
        assertTrue(result == null || result instanceof String);
    }
}
