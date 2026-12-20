package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtilForTests_isWindows_2_SBTest {

    @Test
    public void testIsWindows() {
        // Preserve the original property so we can restore it after the test
        String originalOsName = System.getProperty("os.name");
        try {
            // Simulate a Windows environment
            System.setProperty("os.name", "Windows 10");
            assertTrue("Expected isWindows() to return true for a Windows OS name",
                    EnvUtilForTests.isWindows());

            // Simulate a non‑Windows environment
            System.setProperty("os.name", "Linux");
            assertFalse("Expected isWindows() to return false for a non‑Windows OS name",
                    EnvUtilForTests.isWindows());

            // Edge case: Windows substring not at the start
            System.setProperty("os.name", "MyWindowsOS");
            assertTrue("Expected isWindows() to return true when \"Windows\" appears anywhere in the OS name",
                    EnvUtilForTests.isWindows());

            // Edge case: Empty string
            System.setProperty("os.name", "");
            assertFalse("Expected isWindows() to return false for an empty OS name",
                    EnvUtilForTests.isWindows());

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
