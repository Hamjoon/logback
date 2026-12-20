package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK7OrHigher_5_STest {

    @Test
    public void testIsJDK7OrHigher() {
        // Preserve the original java.version property so we can restore it after the test
        String originalVersion = System.getProperty("java.version");
        try {
            // JDK 6 should return false
            System.setProperty("java.version", "1.6.0_45");
            assertFalse("JDK 6 should not be considered JDK 7 or higher", EnvUtil.isJDK7OrHigher());

            // JDK 7 should return true
            System.setProperty("java.version", "1.7.0_80");
            assertTrue("JDK 7 should be considered JDK 7 or higher", EnvUtil.isJDK7OrHigher());

            // JDK 8 should return true
            System.setProperty("java.version", "1.8.0_231");
            assertTrue("JDK 8 should be considered JDK 7 or higher", EnvUtil.isJDK7OrHigher());

            // JDK 9 (and later) should return true
            System.setProperty("java.version", "9.0.1");
            assertTrue("JDK 9 should be considered JDK 7 or higher", EnvUtil.isJDK7OrHigher());

            // A malformed version string should be handled gracefully (treated as not JDK7+)
            System.setProperty("java.version", "invalid-version");
            // Depending on EnvUtil implementation, it may return false; we assert false here.
            // If the implementation throws, the test will fail, which is acceptable for this scenario.
            assertFalse("Malformed version should not be considered JDK 7 or higher", EnvUtil.isJDK7OrHigher());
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
