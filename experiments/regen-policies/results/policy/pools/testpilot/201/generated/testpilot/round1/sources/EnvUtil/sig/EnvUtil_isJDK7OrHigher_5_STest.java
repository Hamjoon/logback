package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK7OrHigher_5_STest {

    @Test
    public void testIsJDK7OrHigher() {
        // Preserve the original java.version property so we can restore it later
        String originalVersion = System.getProperty("java.version");
        try {
            // JDK 7 should be reported as true
            System.setProperty("java.version", "1.7.0_80");
            assertTrue("JDK 1.7 should be considered JDK7 or higher", EnvUtil.isJDK7OrHigher());

            // JDK 6 should be reported as false
            System.setProperty("java.version", "1.6.0_45");
            assertFalse("JDK 1.6 should NOT be considered JDK7 or higher", EnvUtil.isJDK7OrHigher());

            // JDK 8 should be reported as true
            System.setProperty("java.version", "1.8.0_202");
            assertTrue("JDK 1.8 should be considered JDK7 or higher", EnvUtil.isJDK7OrHigher());

            // JDK 9 (and later) should be reported as true
            System.setProperty("java.version", "9");
            assertTrue("JDK 9 should be considered JDK7 or higher", EnvUtil.isJDK7OrHigher());

            System.setProperty("java.version", "11.0.2");
            assertTrue("JDK 11 should be considered JDK7 or higher", EnvUtil.isJDK7OrHigher());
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
