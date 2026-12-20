package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link EnvUtil#isJDK16OrHigher()}.
 *
 * <p>The result of {@code EnvUtil.isJDK16OrHigher()} is cached at class‑initialisation
 * time.  To verify the behaviour for different {@code java.version} values we load
 * a fresh copy of {@code EnvUtil} with a new {@link ClassLoader} for each scenario.
 * This guarantees that the static initialiser runs after the {@code java.version}
 * system property has been set.</p>
 */
public class EnvUtil_isJDK16OrHigher_6_STest {

    /**
     * Helper that creates a new {@link URLClassLoader} containing the current
     * class‑path, loads {@code ch.qos.logback.core.util.EnvUtil} with it,
     * invokes the public {@code isJDK16OrHigher()} method and returns the result.
     *
     * @param javaVersion the value to set for {@code java.version}
     * @return the value returned by {@code EnvUtil.isJDK16OrHigher()}
     * @throws Exception if reflection or class‑loading fails
     */
    private static boolean invokeIsJDK16OrHigher(String javaVersion) throws Exception {
        // set the system property *before* the class is loaded
        System.setProperty("java.version", javaVersion);

        // build a URLClassLoader that points to the same class‑path as the current JVM
        String classPath = System.getProperty("java.class.path");
        String[] entries = classPath.split(File.pathSeparator);
        URL[] urls = new URL[entries.length];
        for (int i = 0; i < entries.length; i++) {
            urls[i] = new File(entries[i]).toURI().toURL();
        }

        // a fresh loader ensures EnvUtil's static initializer runs again
        try (URLClassLoader loader = new URLClassLoader(urls, null)) {
            Class<?> envUtilClass = Class.forName("ch.qos.logback.core.util.EnvUtil", true, loader);
            Method method = envUtilClass.getMethod("isJDK16OrHigher");
            return (Boolean) method.invoke(null);
        }
    }

    @Test
    public void testIsJDK16OrHigher() throws Exception {
        // Preserve the original property so we can restore it after the test.
        String originalVersion = System.getProperty("java.version");

        try {
            // -----------------------------------------------------------------
            // Scenario 1: JDK version lower than 16 → should return false.
            // -----------------------------------------------------------------
            boolean resultLow = invokeIsJDK16OrHigher("15.0.2");
            assertFalse("JDK 15 should not be considered 16 or higher", resultLow);

            // -----------------------------------------------------------------
            // Scenario 2: JDK version exactly 16 → should return true.
            // -----------------------------------------------------------------
            boolean resultExact = invokeIsJDK16OrHigher("16.0.0");
            assertTrue("JDK 16 should be considered 16 or higher", resultExact);

            // -----------------------------------------------------------------
            // Scenario 3: JDK version higher than 16 (e.g., 17) → should return true.
            // -----------------------------------------------------------------
            boolean resultHigh = invokeIsJDK16OrHigher("17.0.1");
            assertTrue("JDK 17 should be considered 16 or higher", resultHigh);
        } finally {
            // Restore the original property (or clear it if it was not set).
            if (originalVersion != null) {
                System.setProperty("java.version", originalVersion);
            } else {
                System.clearProperty("java.version");
            }
        }
    }
}
