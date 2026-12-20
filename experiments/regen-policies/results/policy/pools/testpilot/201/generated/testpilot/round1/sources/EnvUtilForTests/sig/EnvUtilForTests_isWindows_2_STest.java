package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link EnvUtilForTests#isWindows()}.
 *
 * The test temporarily changes the {@code os.name} system property and
 * forces a cache reset (if the implementation caches the result) to
 * verify that the method returns the expected value for both Windows
 * and non‑Windows platforms.
 */
public class EnvUtilForTests_isWindows_2_STest {

    @Test
    public void testIsWindows() {
        // Preserve the original value so we can restore it after the test.
        String originalOsName = System.getProperty("os.name");
        try {
            // ---- Windows case -------------------------------------------------
            System.setProperty("os.name", "Windows 10");
            resetCacheIfPresent();
            assertTrue("isWindows() should return true for a Windows OS name",
                    EnvUtilForTests.isWindows());

            // ---- Non‑Windows case ---------------------------------------------
            System.setProperty("os.name", "Linux");
            resetCacheIfPresent();
            assertFalse("isWindows() should return false for a non‑Windows OS name",
                    EnvUtilForTests.isWindows());
        } finally {
            // Restore the original property (or clear it if it was not set).
            if (originalOsName != null) {
                System.setProperty("os.name", originalOsName);
            } else {
                System.clearProperty("os.name");
            }
            // Ensure the cache is cleared for any subsequent tests.
            resetCacheIfPresent();
        }
    }

    /**
     * If {@code EnvUtilForTests} caches the result of {@code isWindows()},
     * clear that cache so that a subsequent call recomputes the value based
     * on the current {@code os.name} system property.
     *
     * The implementation of {@code EnvUtilForTests} is not part of this
     * repository, so we defensively try a couple of plausible field names.
     */
    private static void resetCacheIfPresent() {
        // Possible cache field names – adjust if the implementation changes.
        String[] possibleCacheFieldNames = {"isWindowsCache", "isWindows", "windows"};
        for (String fieldName : possibleCacheFieldNames) {
            try {
                Field f = EnvUtilForTests.class.getDeclaredField(fieldName);
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                    f.setAccessible(true);
                    // The cache is expected to be a Boolean or Boolean wrapper.
                    f.set(null, null);
                    // If we successfully cleared a field, we can stop.
                    return;
                }
            } catch (NoSuchFieldException ignored) {
                // Field not present – try the next possible name.
            } catch (IllegalAccessException ignored) {
                // Should not happen because we called setAccessible(true).
            }
        }
        // If none of the expected fields exist, the method likely does not cache
        // the result, and nothing further is required.
    }
}
