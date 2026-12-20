package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK18OrHigher_7_SBTest {

    @Test
    public void testIsJDK18OrHigher() {
        // Preserve the original java.version system property
        String originalVersion = System.getProperty("java.version");

        try {
            // -----------------------------------------------------------------
            // 1. Simulate a JDK 1.7 environment – should return false
            System.setProperty("java.version", "1.7.0_80");
            assertFalse(
                "JDK 1.7 should not be reported as 1.8 or higher",
                EnvUtil.isJDK18OrHigher()
            );

            // -----------------------------------------------------------------
            // 2. Simulate a JDK 1.8 environment – should return true
            System.setProperty("java.version", "1.8.0_231");
            assertTrue(
                "JDK 1.8 should be reported as 1.8 or higher",
                EnvUtil.isJDK18OrHigher()
            );

            // -----------------------------------------------------------------
            // 3. Simulate a JDK 9 (or newer) environment – should also return true
            System.setProperty("java.version", "9");
            assertTrue(
                "JDK 9 should be reported as 1.8 or higher",
                EnvUtil.isJDK18OrHigher()
            );

            // -----------------------------------------------------------------
            // 4. Simulate a future JDK version (e.g., 17) – should return true
            System.setProperty("java.version", "17.0.2");
            assertTrue(
                "JDK 17 should be reported as 1.8 or higher",
                EnvUtil.isJDK18OrHigher()
            );

        } finally {
            // Restore the original java.version property
            if (originalVersion != null) {
                System.setProperty("java.version", originalVersion);
            } else {
                System.clearProperty("java.version");
            }
        }
    }
}
