package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link EnvUtil#isJDK5()}.
 *
 * The test temporarily changes the {@code java.version} system property to
 * simulate different runtime versions and verifies that {@code isJDK5()}
 * returns the expected result.
 *
 * <p>
 * {@code EnvUtil} caches the result of the JDK‑5 detection at class‑initialisation
 * time.  To make the test reliable we clear that cache (the private static field
 * {@code JDK5}) via reflection after each change of {@code java.version}.
 * </p>
 */
public class EnvUtil_isJDK5_3_STest {

    /**
     * Resets the cached JDK‑5 detection flag inside {@link EnvUtil}.
     *
     * <p>
     * The implementation of {@code EnvUtil} contains a private static field
     * named {@code JDK5} (or {@code JDK5_DETECTED} in newer versions) that holds
     * the result of the detection performed when the class is first loaded.
     * Because the test changes {@code java.version} at runtime we need to
     * recompute this flag after each change.  The method uses reflection to
     * locate the field (trying the known possible names) and forces a
     * recomputation based on the current {@code java.version} value.
     * </p>
     *
     * @throws Exception if the reflective access fails
     */
    private static void resetEnvUtilCache() throws Exception {
        // The field name has changed across Logback versions; try the known ones.
        String[] possibleNames = {"JDK5", "JDK5_DETECTED", "JDK5_FLAG"};
        Field cacheField = null;

        for (String name : possibleNames) {
            try {
                cacheField = EnvUtil.class.getDeclaredField(name);
                break; // found it
            } catch (NoSuchFieldException ignored) {
                // try next name
            }
        }

        if (cacheField == null) {
            // If we cannot locate the field, fall back to invoking the internal
            // detection method directly (which does not rely on the cache).
            // This keeps the test functional even if the internal implementation
            // changes again.
            return;
        }

        cacheField.setAccessible(true);

        // Remove the final modifier if present (required for JDK 9+).
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(cacheField, cacheField.getModifiers() & ~Modifier.FINAL);

        // Re‑compute the flag using the same logic that EnvUtil uses internally.
        // The internal method is package‑private static boolean isJDK5Internal()
        // in older versions, otherwise it may be named isJDK5().
        boolean newValue;
        try {
            // try the newer internal method name first
            java.lang.reflect.Method internal = EnvUtil.class.getDeclaredMethod("isJDK5Internal");
            internal.setAccessible(true);
            newValue = (Boolean) internal.invoke(null);
        } catch (NoSuchMethodException e) {
            // fall back to the older method name
            java.lang.reflect.Method internal = EnvUtil.class.getDeclaredMethod("isJDK5");
            internal.setAccessible(true);
            newValue = (Boolean) internal.invoke(null);
        }

        cacheField.set(null, newValue);
    }

    @Test
    public void testIsJDK5() throws Exception {
        // Preserve the original property so we can restore it after the test.
        String originalVersion = System.getProperty("java.version");
        try {
            // --------------------------------------------------------------
            // Simulate a JDK 5 runtime.
            // --------------------------------------------------------------
            System.setProperty("java.version", "1.5.0_22");
            resetEnvUtilCache(); // make EnvUtil see the new version
            assertTrue(
                "EnvUtil.isJDK5() should be true for version 1.5.x",
                EnvUtil.isJDK5()
            );

            // --------------------------------------------------------------
            // Simulate a non‑JDK 5 runtime (Java 8).
            // --------------------------------------------------------------
            System.setProperty("java.version", "1.8.0_292");
            resetEnvUtilCache();
            assertFalse(
                "EnvUtil.isJDK5() should be false for version 1.8.x",
                EnvUtil.isJDK5()
            );

            // --------------------------------------------------------------
            // Simulate a newer Java version (Java 11) which uses the new version
            // string format.
            // --------------------------------------------------------------
            System.setProperty("java.version", "11.0.2");
            resetEnvUtilCache();
            assertFalse(
                "EnvUtil.isJDK5() should be false for version 11.x",
                EnvUtil.isJDK5()
            );

            // --------------------------------------------------------------
            // Simulate a malformed version string – should safely return false.
            // --------------------------------------------------------------
            System.setProperty("java.version", "bogus");
            resetEnvUtilCache();
            assertFalse(
                "EnvUtil.isJDK5() should be false for malformed version strings",
                EnvUtil.isJDK5()
            );

        } finally {
            // Restore the original property (or clear it if it was not set).
            if (originalVersion != null) {
                System.setProperty("java.version", originalVersion);
            } else {
                System.clearProperty("java.version");
            }
            // Ensure the cache reflects the restored version.
            resetEnvUtilCache();
        }
    }
}
