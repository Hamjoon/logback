package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK18OrHigher_7_STest {

    @Test
    public void testIsJDK18OrHigher() {
        // Preserve the original java.version system property
        String originalVersion = System.getProperty("java.version");
        try {
            // Version lower than 1.8 should return false
            System.setProperty("java.version", "1.7.0_80");
            assertFalse("JDK 1.7 should not be considered 1.8 or higher",
                    EnvUtil.isJDK18OrHigher());

            // Exact 1.8 version should return true
            System.setProperty("java.version", "1.8.0_231");
            assertTrue("JDK 1.8 should be considered 1.8 or higher",
                    EnvUtil.isJDK18OrHigher());

            // Any version higher than 1.8 (e.g., 9, 11) should return true
            System.setProperty("java.version", "9");
            assertTrue("JDK 9 should be considered 1.8 or higher",
                    EnvUtil.isJDK18OrHigher());

            System.setProperty("java.version", "11.0.2");
            assertTrue("JDK 11 should be considered 1.8 or higher",
                    EnvUtil.isJDK18OrHigher());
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
