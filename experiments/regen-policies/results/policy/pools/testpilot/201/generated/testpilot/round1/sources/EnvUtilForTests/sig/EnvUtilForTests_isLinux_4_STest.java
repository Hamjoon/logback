package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtilForTests_isLinux_4_STest {

    @Test
    public void testIsLinux() {
        // Preserve the original os.name property so we can restore it after the test
        String originalOsName = System.getProperty("os.name");
        try {
            // Simulate a Linux environment
            System.setProperty("os.name", "Linux");
            assertTrue("isLinux() should return true for OS name containing 'Linux'",
                    EnvUtilForTests.isLinux());

            // Simulate a non‑Linux environment (Windows)
            System.setProperty("os.name", "Windows 10");
            assertFalse("isLinux() should return false for OS name not containing 'Linux'",
                    EnvUtilForTests.isLinux());

            // Simulate a different non‑Linux environment (macOS)
            System.setProperty("os.name", "Mac OS X");
            assertFalse("isLinux() should return false for OS name not containing 'Linux'",
                    EnvUtilForTests.isLinux());

            // Simulate a Linux variant with extra description
            System.setProperty("os.name", "Linux (Ubuntu)");
            assertTrue("isLinux() should return true for OS name containing 'Linux' with extra text",
                    EnvUtilForTests.isLinux());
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
