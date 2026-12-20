package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isWindows_10_STest {

    @Test
    public void testIsWindows() {
        // Preserve the original os.name property so we can restore it after the test
        String originalOsName = System.getProperty("os.name");
        try {
            // Simulate a Windows environment
            System.setProperty("os.name", "Windows 10");
            assertTrue("EnvUtil.isWindows() should return true for Windows OS", EnvUtil.isWindows());

            // Simulate a non‑Windows environment
            System.setProperty("os.name", "Linux");
            assertFalse("EnvUtil.isWindows() should return false for non‑Windows OS", EnvUtil.isWindows());

            // Simulate another non‑Windows OS name
            System.setProperty("os.name", "Mac OS X");
            assertFalse("EnvUtil.isWindows() should return false for macOS", EnvUtil.isWindows());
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
