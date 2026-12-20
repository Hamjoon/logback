package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK21OrHigher_8_SDTest {

    @Test
    public void testIsJDK21OrHigher() {
        // Preserve the original java.version system property
        String originalVersion = System.getProperty("java.version");
        try {
            // Simulate JDK 21 – the method should return true
            System.setProperty("java.version", "21.0.0");
            assertTrue("Expected true for java.version=21.0.0", EnvUtil.isJDK21OrHigher());

            // Simulate JDK 20 – the method should return false
            System.setProperty("java.version", "20.0.2");
            assertFalse("Expected false for java.version=20.0.2", EnvUtil.isJDK21OrHigher());
        } finally {
            // Restore the original property to avoid side‑effects for other tests
            if (originalVersion != null) {
                System.setProperty("java.version", originalVersion);
            } else {
                System.clearProperty("java.version");
            }
        }
    }
}
