package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link EnvUtil#isJDK6OrHigher()}.
 *
 * <p>The original implementation caches the result of the JDK version check
 * in a static field.  To verify the logic we need a fresh copy of {@code EnvUtil}
 * for each version we want to test.  This is achieved by loading the class with
 * a new {@link URLClassLoader} for every iteration, which forces the static
 * initializer to run again using the current {@code java.version} system
 * property.</p>
 */
public class EnvUtil_isJDK6OrHigher_4_STest {

    /**
     * Helper that creates a new {@link URLClassLoader} containing the current
     * class‑path entries.  The parent is {@code null} so that the loader does
     * not reuse already loaded classes from the current JVM (except for the
     * bootstrap classes which are always visible).
     */
    private static ClassLoader newIsolatedClassLoader() throws Exception {
        String classPath = System.getProperty("java.class.path");
        String[] entries = classPath.split(File.pathSeparator);
        URL[] urls = new URL[entries.length];
        for (int i = 0; i < entries.length; i++) {
            urls[i] = new File(entries[i]).toURI().toURL();
        }
        // parent = null → bootstrap only (java.* classes).  This guarantees a
        // fresh load of EnvUtil for each test iteration.
        return new URLClassLoader(urls, null);
    }

    @Test
    public void testIsJDK6OrHigher() throws Exception {
        // Preserve the original property so we can restore it after the test.
        String originalJavaVersion = System.getProperty("java.version");

        try {
            // Versions to test together with the expected result.
            String[] versions = {"1.5.0_22", "1.6.0_45", "1.8.0_212"};
            boolean[] expected = {false, true, true};

            for (int i = 0; i < versions.length; i++) {
                System.setProperty("java.version", versions[i]);

                // Load a fresh copy of EnvUtil.
                ClassLoader cl = newIsolatedClassLoader();
                Class<?> envUtilClass = Class.forName(
                        "ch.qos.logback.core.util.EnvUtil", true, cl);

                // Invoke the public static method.
                Method isJDK6OrHigher = envUtilClass.getMethod("isJDK6OrHigher");
                boolean result = (Boolean) isJDK6OrHigher.invoke(null);

                assertEquals("java.version = " + versions[i],
                        expected[i], result);
            }
        } finally {
            // Restore the original system property.
            if (originalJavaVersion != null) {
                System.setProperty("java.version", originalJavaVersion);
            } else {
                System.clearProperty("java.version");
            }
        }
    }
}
