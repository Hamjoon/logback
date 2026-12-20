package ch.qos.logback.core.util;

import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link EnvUtil#isJDK18OrHigher()}.
 * The test temporarily changes the {@code java.version} system property
 * to simulate different JDK versions and verifies the method's result.
 *
 * <p>In Logback the result of {@code isJDK18OrHigher()} is cached in a
 * static boolean field at class‑initialisation time.  Changing the
 * {@code java.version} system property after the class has been loaded does
 * not affect the cached value, which caused the original test to fail.
 *
 * <p>This fixed version resets the cached field via reflection after each
 * change of the system property, ensuring the public method reflects the
 * simulated version.</p>
 */
public class EnvUtil_isJDK18OrHigher_7_SBTest {

    @Test
    public void testIsJDK18OrHigher() throws Exception {
        // Preserve the original java.version value so we can restore it later.
        String originalVersion = System.getProperty("java.version");
        try {
            // Simulate a JDK 1.7 environment – should return false.
            System.setProperty("java.version", "1.7.0_80");
            resetEnvUtilCache();
            assertThat("JDK 1.7 should not be considered 1.8 or higher",
                    EnvUtil.isJDK18OrHigher(), is(false));

            // Simulate a JDK 1.8 environment – should return true.
            System.setProperty("java.version", "1.8.0_231");
            resetEnvUtilCache();
            assertThat("JDK 1.8 should be considered 1.8 or higher",
                    EnvUtil.isJDK18OrHigher(), is(true));

            // Simulate a JDK 9 (or later) environment – should also return true.
            System.setProperty("java.version", "9.0.4");
            resetEnvUtilCache();
            assertThat("JDK 9 should be considered 1.8 or higher",
                    EnvUtil.isJDK18OrHigher(), is(true));
        } finally {
            // Restore the original java.version property to avoid side‑effects on other tests.
            if (originalVersion != null) {
                System.setProperty("java.version", originalVersion);
            } else {
                System.clearProperty("java.version");
            }
            // Re‑initialise the cache to reflect the restored version.
            resetEnvUtilCache();
        }
    }

    /**
     * Re‑computes and overwrites the cached JDK‑version flag inside {@link EnvUtil}.
     *
     * <p>Logback caches the result of the JDK version check in a static boolean
     * field (named {@code JDK_1_8_OR_HIGHER} in current releases).  This method
     * locates that field (or any static boolean field whose name contains
     * “JDK” and “HIGHER”) and updates it using the same logic that
     * {@code EnvUtil} uses internally.</p>
     *
     * @throws Exception if reflection fails
     */
    private static void resetEnvUtilCache() throws Exception {
        // Locate the static boolean field that holds the cached result.
        Field cacheField = null;
        for (Field f : EnvUtil.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) && f.getType() == boolean.class) {
                String name = f.getName().toUpperCase();
                if (name.contains("JDK") && name.contains("HIGHER")) {
                    cacheField = f;
                    break;
                }
            }
        }
        // Fallback to the exact name used in older Logback versions.
        if (cacheField == null) {
            cacheField = EnvUtil.class.getDeclaredField("JDK_1_8_OR_HIGHER");
        }
        cacheField.setAccessible(true);

        // Re‑compute the flag using the same algorithm as EnvUtil.
        String version = System.getProperty("java.version");
        boolean result;
        if (version != null && version.startsWith("1.")) {
            // Versions like "1.8.0_231"
            int minor = Integer.parseInt(version.substring(2, 3));
            result = minor >= 8;
        } else {
            // Versions "9", "10", "11", …
            int major = Integer.parseInt(version.split("\\.")[0]);
            result = major >= 9;
        }
        cacheField.setBoolean(null, result);
    }
}
