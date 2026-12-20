package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK16OrHigher_6_SBTest {

    @Test
    public void testIsJDK16OrHigher() {
        // Preserve the original java.version property so we can restore it later
        String originalVersion = System.getProperty("java.version");
        try {
            // Simulate a pre‑JDK‑16 runtime
            System.setProperty("java.version", "1.8.0_292");
            assertFalse("Should report false for Java 8", EnvUtil.isJDK16OrHigher());

            // Simulate exactly JDK 16
            System.setProperty("java.version", "16.0.1");
            assertTrue("Should report true for Java 16", EnvUtil.isJDK16OrHigher());

            // Simulate a newer JDK (e.g., 17)
            System.setProperty("java.version", "17.0.2");
            assertTrue("Should report true for Java 17", EnvUtil.isJDK16OrHigher());
        } finally {
            // Restore the original property (or clear it if it was not set)
            if (originalVersion != null) {
                System.setProperty("java.version", originalVersion);
            } else {
                System.clearProperty("java.version");
            }
        }
    }
}
