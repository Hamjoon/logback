package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isWindows_10_SBTest {

    @Test
    public void testIsWindows() {
        // Preserve the original value so we can restore it after the test
        String originalOsName = System.getProperty("os.name");
        try {
            // Simulate a Windows environment
            System.setProperty("os.name", "Windows 10");
            assertTrue("Expected true for 'Windows 10'", EnvUtil.isWindows());

            // Another Windows variant
            System.setProperty("os.name", "Windows");
            assertTrue("Expected true for 'Windows'", EnvUtil.isWindows());

            // Simulate a non‑Windows environment
            System.setProperty("os.name", "Linux");
            assertFalse("Expected false for 'Linux'", EnvUtil.isWindows());

            // Another non‑Windows variant
            System.setProperty("os.name", "Mac OS X");
            assertFalse("Expected false for 'Mac OS X'", EnvUtil.isWindows());
        } finally {
            // Restore the original property (or clear it if it was not set)
            if (originalOsName != null) {
                System.setProperty("os.name", originalOsName);
            } else {
                System.clearProperty("os.name");
            }
        }
    }
}
