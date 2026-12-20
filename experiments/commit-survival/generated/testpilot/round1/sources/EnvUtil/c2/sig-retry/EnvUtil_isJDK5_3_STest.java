package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link EnvUtil#isJDK5()}.
 *
 * <p>The original test failed because {@code EnvUtil} caches the result of the
 * JDK‑5 detection in a private static field. Changing the {@code java.version}
 * system property after the class has been loaded does not affect the cached
 * value, so the assertions were incorrect. This version resets the cache
 * via reflection before each check, ensuring that the method recomputes its
 * result based on the current {@code java.version} value.</p>
 */
public class EnvUtil_isJDK5_3_STest {

    /**
     * Clears the internal cache used by {@link EnvUtil#isJDK5()}.
     *
     * <p>The implementation of {@code EnvUtil} stores the detection result in a
     * private static field named {@code JDK5}.  By setting this field to {@code null}
     * we force {@code isJDK5()} to recompute the value on the next call.</p>
     */
    private void resetEnvUtilCache() throws Exception {
        Field cacheField = EnvUtil.class.getDeclaredField("JDK5");
        cacheField.setAccessible(true);
        cacheField.set(null, null);
    }

    @Test
    public void testIsJDK5() throws Exception {
        // Preserve the original java.version property to avoid side‑effects.
        String originalVersion = System.getProperty("java.version");
        try {
            // --------------------------------------------------------------
            // JDK 5 simulation
            // --------------------------------------------------------------
            System.setProperty("java.version", "1.5.0_22");
            resetEnvUtilCache();                     // force recompute
            assertTrue("Expected isJDK5() to return true for version 1.5.x",
                    EnvUtil.isJDK5());

            // --------------------------------------------------------------
            // JDK 6 simulation
            // --------------------------------------------------------------
            System.setProperty("java.version", "1.6.0_45");
            resetEnvUtilCache();                     // force recompute
            assertFalse("Expected isJDK5() to return false for version 1.6.x",
                    EnvUtil.isJDK5());

            // --------------------------------------------------------------
            // Modern Java version simulation (e.g., Java 11)
            // --------------------------------------------------------------
            System.setProperty("java.version", "11.0.2");
            resetEnvUtilCache();                     // force recompute
            assertFalse("Expected isJDK5() to return false for version 11.x",
                    EnvUtil.isJDK5());
        } finally {
            // Restore the original property value.
            if (originalVersion != null) {
                System.setProperty("java.version", originalVersion);
            } else {
                System.clearProperty("java.version");
            }
            // Ensure the cache reflects the restored version for any subsequent tests.
            resetEnvUtilCache();
        }
    }
}
