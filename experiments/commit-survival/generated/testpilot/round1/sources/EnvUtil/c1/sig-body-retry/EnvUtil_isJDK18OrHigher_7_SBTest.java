package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;

/**
 * Tests for {@link EnvUtil#isJDK18OrHigher()}.
 *
 * <p>
 * The original test failed because {@code EnvUtil} caches the Java version
 * during class initialisation. Changing {@code java.version} after the class
 * has been loaded does not affect the result of {@code isJDK18OrHigher()}.
 * </p>
 *
 * <p>
 * To reliably simulate different Java versions we load {@code EnvUtil} in a
 * fresh {@link URLClassLoader} for each test case. This guarantees that the
 * class is initialised after the {@code java.version} system property has been
 * set to the desired value.
 * </p>
 */
public class EnvUtil_isJDK18OrHigher_7_SBTest {

    /**
     * Loads {@code EnvUtil} with a brand‑new class loader and invokes
     * {@code isJDK18OrHigher()}.
     *
     * @return the result of {@code EnvUtil.isJDK18OrHigher()} in the fresh
     *         class‑loader context
     * @throws Exception if reflection or class‑loading fails
     */
    private boolean invokeIsJDK18OrHigherInIsolatedClassLoader() throws Exception {
        // Obtain the URLs that constitute the current class‑path (the same URLs
        // that loaded the original EnvUtil class).  Using the parent of null
        // ensures complete isolation – no cached static fields are shared.
        ClassLoader parent = null; // no parent → complete isolation
        URL[] urls = ((URLClassLoader) EnvUtil.class.getClassLoader()).getURLs();
        try (URLClassLoader isolatedCl = new URLClassLoader(urls, parent)) {
            Class<?> envUtilClass = Class.forName("ch.qos.logback.core.util.EnvUtil", true, isolatedCl);
            Method method = envUtilClass.getMethod("isJDK18OrHigher");
            return (Boolean) method.invoke(null);
        }
    }

    @Test
    public void testIsJDK18OrHigher() throws Exception {
        // Preserve the original java.version system property so we can restore it later.
        String originalJavaVersion = System.getProperty("java.version");

        try {
            // -----------------------------------------------------------------
            // Simulate a JDK 1.8 runtime – should be reported as JDK 18 or higher.
            // -----------------------------------------------------------------
            System.setProperty("java.version", "1.8.0_292");
            assertTrue("JDK 1.8 should be considered 18 or higher",
                    invokeIsJDK18OrHigherInIsolatedClassLoader());

            // -----------------------------------------------------------------
            // Simulate a JDK 1.7 runtime – should NOT be reported as JDK 18 or higher.
            // -----------------------------------------------------------------
            System.setProperty("java.version", "1.7.0_80");
            assertFalse("JDK 1.7 should NOT be considered 18 or higher",
                    invokeIsJDK18OrHigherInIsolatedClassLoader());

            // -----------------------------------------------------------------
            // Simulate a future JDK 18 runtime – should be reported as JDK 18 or higher.
            // -----------------------------------------------------------------
            System.setProperty("java.version", "18.0.0");
            assertTrue("JDK 18 should be considered 18 or higher",
                    invokeIsJDK18OrHigherInIsolatedClassLoader());

            // -----------------------------------------------------------------
            // Simulate a JDK 17 runtime – should NOT be reported as JDK 18 or higher.
            // -----------------------------------------------------------------
            System.setProperty("java.version", "17.0.2");
            assertFalse("JDK 17 should NOT be considered 18 or higher",
                    invokeIsJDK18OrHigherInIsolatedClassLoader());

        } finally {
            // Restore the original property (or clear it if it was not set).
            if (originalJavaVersion != null) {
                System.setProperty("java.version", originalJavaVersion);
            } else {
                System.clearProperty("java.version");
            }
        }
    }
}
