package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isWindows_11_STest {

    @Test
    public void testIsWindows() {
        // Preserve the original os.name property to avoid side‑effects.
        String originalOsName = System.getProperty("os.name");
        try {
            // Simulate a Windows environment.
            System.setProperty("os.name", "Windows 10");
            assertTrue("EnvUtil.isWindows() should return true for Windows OS", EnvUtil.isWindows());

            // Simulate a non‑Windows environment.
            System.setProperty("os.name", "Linux");
            assertFalse("EnvUtil.isWindows() should return false for non‑Windows OS", EnvUtil.isWindows());

            // Edge case: different case but still a Windows identifier.
            System.setProperty("os.name", "WINDOWS 7");
            assertTrue("EnvUtil.isWindows() should be case‑insensitive for Windows OS names", EnvUtil.isWindows());

        } finally {
            // Restore the original property (or clear it if it was not set).
            if (originalOsName != null) {
                System.setProperty("os.name", originalOsName);
            } else {
                System.clearProperty("os.name");
            }
        }
    }
}
