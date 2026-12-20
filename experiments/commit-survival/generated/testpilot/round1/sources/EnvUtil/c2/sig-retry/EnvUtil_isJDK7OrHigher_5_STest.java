package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests {@link EnvUtil#isJDK7OrHigher()} without relying on a specific
 * internal field name. The test temporarily changes the {@code java.version}
 * system property and forces a cache reset (if the implementation caches the
 * result) before invoking the method.
 */
public class EnvUtil_isJDK7OrHigher_5_STest {

    /**
     * Resets the internal cache used by {@link EnvUtil} (if any).  Newer
     * Logback versions cache the result in a static boolean field named
     * {@code JDK7_OR_HIGHER_CALCULATED}.  Older versions may not have a
     * cache at all.  This method silently ignores missing fields.
     */
    private void resetCache() {
        try {
            Field calculated = EnvUtil.class.getDeclaredField("JDK7_OR_HIGHER_CALCULATED");
            calculated.setAccessible(true);
            calculated.setBoolean(null, false);
        } catch (NoSuchFieldException ignored) {
            // No cache field – nothing to reset.
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Unable to reset EnvUtil cache", e);
        }
    }

    @Test
    public void testIsJDK7OrHigher() throws Exception {
        // Preserve the original java.version value so we can restore it later.
        String originalVersion = System.getProperty("java.version");

        try {
            // ------------------------------------------------------------
            // 1. Simulate a JDK 7+ runtime (e.g. 1.8.0_212)
            // ------------------------------------------------------------
            System.setProperty("java.version", "1.8.0_212");
            resetCache(); // force recomputation
            assertTrue(
                "EnvUtil.isJDK7OrHigher() should return true for java.version 1.8.x",
                EnvUtil.isJDK7OrHigher()
            );

            // ------------------------------------------------------------
            // 2. Simulate a pre‑JDK‑7 runtime (e.g. 1.6.0_45)
            // ------------------------------------------------------------
            System.setProperty("java.version", "1.6.0_45");
            resetCache(); // force recomputation
            assertFalse(
                "EnvUtil.isJDK7OrHigher() should return false for java.version 1.6.x",
                EnvUtil.isJDK7OrHigher()
            );

            // ------------------------------------------------------------
            // 3. Simulate exactly JDK 7 (e.g. 1.7.0_80)
            // ------------------------------------------------------------
            System.setProperty("java.version", "1.7.0_80");
            resetCache(); // force recomputation
            assertTrue(
                "EnvUtil.isJDK7OrHigher() should return true for java.version 1.7.x",
                EnvUtil.isJDK7OrHigher()
            );
        } finally {
            // Restore the original java.version property (or clear it if it was null)
            if (originalVersion != null) {
                System.setProperty("java.version", originalVersion);
            } else {
                System.clearProperty("java.version");
            }
            // Ensure the cache is back to a clean state for any subsequent tests.
            resetCache();
        }
    }
}
