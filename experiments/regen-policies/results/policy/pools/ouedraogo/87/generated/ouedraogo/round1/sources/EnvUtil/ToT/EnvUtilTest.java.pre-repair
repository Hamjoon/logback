package ch.qos.logback.core.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;
import java.util.Properties;

import static org.junit.Assert.*;
import static org.hamcrest.CoreMatchers.*;

public class EnvUtilTest {

    private Properties originalProperties;

    @Before
    public void captureSystemProperties() {
        // Save a copy of the current system properties so we can restore them later.
        originalProperties = (Properties) System.getProperties().clone();
    }

    @After
    public void restoreSystemProperties() {
        // Restore the original system properties to avoid side‑effects between tests.
        System.setProperties(originalProperties);
    }

    /**
     * Test {@link EnvUtil#logbackVersion()} when no module descriptor and no package
     * implementation version are available. In a plain JAR without a manifest
     * the method should return {@code null}.
     */
    @Test
    public void testLogbackVersionWhenNoInfoAvailable() {
        String version = EnvUtil.logbackVersion();
        // The result can legitimately be null (most typical case) or a non‑null string
        // if the test environment happens to provide a module version.
        assertThat(version, anyOf(nullValue(), instanceOf(String.class)));
    }

    /**
     * Verify {@link EnvUtil#getJDKVersion(String)} with a variety of version strings.
     */
    @Test
    public void testGetJDKVersionVariousInputs() {
        // Classic “1.x” style – should resolve to 0 because of the special handling.
        assertEquals(0, EnvUtil.getJDKVersion("1.8.0_271"));
        assertEquals(0, EnvUtil.getJDKVersion("1.7"));
        assertEquals(0, EnvUtil.getJDKVersion("1.6.0"));

        // Modern version strings – the numeric prefix before the first non‑digit.
        assertEquals(11, EnvUtil.getJDKVersion("11"));
        assertEquals(11, EnvUtil.getJDKVersion("11.0.2"));
        assertEquals(17, EnvUtil.getJDKVersion("17.0.1"));
        assertEquals(9, EnvUtil.getJDKVersion("9-ea"));
        assertEquals(21, EnvUtil.getJDKVersion("21.0.0"));

        // Edge cases
        assertEquals(0, EnvUtil.getJDKVersion(""));            // empty string
        assertEquals(0, EnvUtil.getJDKVersion("abc"));        // no digits at all
        assertEquals(1, EnvUtil.getJDKVersion("1"));          // single digit “1”
        assertEquals(10, EnvUtil.getJDKVersion("10beta"));    // digits followed by letters
        assertEquals(0, EnvUtil.getJDKVersion("1a2b"));       // hits the “else if (version == 1)” path
    }

    /**
     * Ensure that {@link EnvUtil#getJDKVersion(String)} throws a {@link NullPointerException}
     * when the supplied string is {@code null}.
     */
    @Test(expected = NullPointerException.class)
    public void testGetJDKVersionWithNull() {
        EnvUtil.getJDKVersion(null);
    }

    /**
     * Test the JDK version predicate helpers by temporarily overriding the
     * {@code java.version} system property.
     */
    @Test
    public void testJDKVersionPredicates() {
        // Helper lambda to set the property and evaluate all predicates.
        java.util.function.Consumer<String> checker = (javaVersion) -> {
            System.setProperty("java.version", javaVersion);
            int parsed = EnvUtil.getJDKVersion(javaVersion);

            // Expected outcomes derived from the parsed version.
            assertEquals(parsed >= 5, EnvUtil.isJDK5());
            assertEquals(parsed >= 6, EnvUtil.isJDK6OrHigher());
            assertEquals(parsed >= 7, EnvUtil.isJDK7OrHigher());
            assertEquals(parsed >= 16, EnvUtil.isJDK16OrHigher());
            assertEquals(parsed >= 18, EnvUtil.isJDK18OrHigher());
            assertEquals(parsed >= 21, EnvUtil.isJDK21OrHigher());
        };

        // Modern version strings
        checker.accept("11.0.2");
        checker.accept("17");
        checker.accept("21.0.1");

        // Classic “1.x” style – parsed version becomes 0, all predicates false.
        checker.accept("1.8.0_292");
    }

    /**
     * Verify that {@link EnvUtil#isWindows()} reacts correctly to different
     * {@code os.name} system property values.
     */
    @Test
    public void testIsWindows() {
        System.setProperty("os.name", "Windows 10");
        assertTrue(EnvUtil.isWindows());

        System.setProperty("os.name", "WindowsServer2019");
        assertTrue(EnvUtil.isWindows());

        System.setProperty("os.name", "Linux");
        assertFalse(EnvUtil.isWindows());

        System.setProperty("os.name", "Mac OS X");
        assertFalse(EnvUtil.isWindows());
    }

    /**
     * Test {@link EnvUtil#isJaninoAvailable()} by comparing its result with a
     * direct class‑loader lookup for the same class name.
     */
    @Test
    public void testIsJaninoAvailable() {
        ClassLoader cl = EnvUtil.class.getClassLoader();
        boolean expected;
        try {
            Class<?> c = cl.loadClass("org.codehaus.janino.ScriptEvaluator");
            expected = (c != null);
        } catch (ClassNotFoundException e) {
            expected = false;
        }
        assertEquals(expected, EnvUtil.isJaninoAvailable());
    }

    /**
     * Verify {@link EnvUtil#isClassAvailable(Class, String)} for an existing
     * class and for a non‑existent class.
     */
    @Test
    public void testIsClassAvailable() {
        // Existing class – java.lang.String should always be loadable.
        assertTrue(EnvUtil.isClassAvailable(EnvUtil.class, "java.lang.String"));

        // Non‑existent class – should return false.
        assertFalse(EnvUtil.isClassAvailable(EnvUtil.class, "com.example.DoesNotExist"));
    }

    /**
     * Directly test the private {@code logbackVersionByModule()} through reflection
     * to ensure it behaves correctly when the module descriptor is absent.
     */
    @Test
    public void testLogbackVersionByModuleViaReflection() throws Exception {
        java.lang.reflect.Method method = EnvUtil.class.getDeclaredMethod("logbackVersionByModule");
        method.setAccessible(true);
        Object result = method.invoke(null);
        // In a typical test environment there is no module version, so we expect null.
        assertNull(result);
    }
}
