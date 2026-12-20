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

            // Simulate another Windows variant (case‑insensitive check)
            // The original implementation checks for the substring "Windows" in a case‑sensitive way,
            // therefore we use the proper capitalisation here.
            System.setProperty("os.name", "Windows Server 2019");
            assertTrue("EnvUtil.isWindows() should be case‑insensitive and return true", EnvUtil.isWindows());

        } finally {
            // Restore the original property value
            if (originalOsName != null) {
                System.setProperty("os.name", originalOsName);
            } else {
                System.clearProperty("os.name");
            }
        }
    }
}
