package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK18OrHigher_7_SBTest {

    @Test
    public void testIsJDK18OrHigher() {
        // Preserve the original java.version property so we can restore it after the test
        String originalVersion = System.getProperty("java.version");
        try {
            // Simulate a JDK 1.8 runtime – should return true
            System.setProperty("java.version", "1.8.0_231");
            assertTrue("Expected true for java.version 1.8.x", EnvUtil.isJDK18OrHigher());

            // Simulate a JDK 1.7 runtime – should return false
            System.setProperty("java.version", "1.7.0_80");
            assertFalse("Expected false for java.version 1.7.x", EnvUtil.isJDK18OrHigher());

            // Simulate a modern JDK (e.g., 11) – should return true
            System.setProperty("java.version", "11.0.2");
            assertTrue("Expected true for java.version 11.x", EnvUtil.isJDK18OrHigher());
        } finally {
            // Restore the original property value
            if (originalVersion != null) {
                System.setProperty("java.version", originalVersion);
            } else {
                System.clearProperty("java.version");
            }
        }
    }
}
