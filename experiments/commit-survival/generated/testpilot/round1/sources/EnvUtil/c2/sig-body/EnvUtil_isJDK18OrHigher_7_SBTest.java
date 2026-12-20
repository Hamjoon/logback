package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class EnvUtil_isJDK18OrHigher_7_SBTest {

    @Test
    public void testIsJDK18OrHigher() throws Exception {
        // Preserve original java.version value
        String originalVersion = System.getProperty("java.version");

        try {
            // Helper to reset the cached JDK version inside EnvUtil
            final Field jdkVersionField = EnvUtil.class.getDeclaredField("JDK_VERSION");
            jdkVersionField.setAccessible(true);
            // -----------------------------------------------------------------
            // 1. Simulate a JDK 1.7 environment – should return false
            System.setProperty("java.version", "1.7.0_80");
            jdkVersionField.setInt(null, -1); // clear cache
            assertFalse("JDK 1.7 should not be reported as 1.8 or higher",
                    EnvUtil.isJDK18OrHigher());

            // -----------------------------------------------------------------
            // 2. Simulate a JDK 1.8 environment – should return true
            System.setProperty("java.version", "1.8.0_231");
            jdkVersionField.setInt(null, -1); // clear cache
            assertTrue("JDK 1.8 should be reported as 1.8 or higher",
                    EnvUtil.isJDK18OrHigher());

            // -----------------------------------------------------------------
            // 3. Simulate a JDK 9 (or newer) environment – should also return true
            System.setProperty("java.version", "9");
            jdkVersionField.setInt(null, -1); // clear cache
            assertTrue("JDK 9 should be reported as 1.8 or higher",
                    EnvUtil.isJDK18OrHigher());

            // -----------------------------------------------------------------
            // 4. Simulate a future JDK version (e.g., 17) – should return true
            System.setProperty("java.version", "17.0.2");
            jdkVersionField.setInt(null, -1); // clear cache
            assertTrue("JDK 17 should be reported as 1.8 or higher",
                    EnvUtil.isJDK18OrHigher());

        } finally {
            // Restore original java.version and clear cache
            if (originalVersion != null) {
                System.setProperty("java.version", originalVersion);
            } else {
                System.clearProperty("java.version");
            }
            // Reset cache to avoid side‑effects for other tests
            Field jdkVersionField = EnvUtil.class.getDeclaredField("JDK_VERSION");
            jdkVersionField.setAccessible(true);
            jdkVersionField.setInt(null, -1);
        }
    }
}
