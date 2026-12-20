package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK16OrHigher_6_STest {

    @Test
    public void testIsJDK16OrHigher() {
        // Preserve the original java.version property
        String originalVersion = System.getProperty("java.version");
        try {
            // JDK 16 exact
            System.setProperty("java.version", "16");
            assertTrue("Expected true for version 16", EnvUtil.isJDK16OrHigher());

            // JDK 15 (lower)
            System.setProperty("java.version", "15.0.2");
            assertFalse("Expected false for version 15.0.2", EnvUtil.isJDK16OrHigher());

            // JDK 17 (higher)
            System.setProperty("java.version", "17.0.1");
            assertTrue("Expected true for version 17.0.1", EnvUtil.isJDK16OrHigher());

            // Legacy version string (Java 8)
            System.setProperty("java.version", "1.8.0_292");
            assertFalse("Expected false for version 1.8.0_292", EnvUtil.isJDK16OrHigher());
        } finally {
            // Restore the original property (or clear if it was not set)
            if (originalVersion != null) {
                System.setProperty("java.version", originalVersion);
            } else {
                System.clearProperty("java.version");
            }
        }
    }
}
