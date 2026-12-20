package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtilForTests_isWindows_2_STest {

    @Test
    public void testIsWindows() {
        // Preserve the original os.name property so we can restore it after the test
        String originalOsName = System.getProperty("os.name");
        try {
            // Simulate a Windows environment
            System.setProperty("os.name", "Windows 10");
            assertTrue("Expected isWindows() to return true for Windows OS", EnvUtilForTests.isWindows());

            // Simulate a non‑Windows environment
            System.setProperty("os.name", "Linux");
            assertFalse("Expected isWindows() to return false for non‑Windows OS", EnvUtilForTests.isWindows());

            // Simulate another non‑Windows environment with a different name
            System.setProperty("os.name", "Mac OS X");
            assertFalse("Expected isWindows() to return false for macOS", EnvUtilForTests.isWindows());

        } finally {
            // Restore the original os.name property
            if (originalOsName != null) {
                System.setProperty("os.name", originalOsName);
            } else {
                System.clearProperty("os.name");
            }
        }
    }
}
