package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtilForTests_isMac_3_STest {

    @Test
    public void testIsMac() {
        // Preserve the original os.name property so we can restore it after the test
        String originalOsName = System.getProperty("os.name");

        try {
            // Case 1: macOS should be detected as Mac
            System.setProperty("os.name", "Mac OS X");
            assertTrue("Expected isMac() to return true for 'Mac OS X'", EnvUtilForTests.isMac());

            // Case 2: a non‑Mac OS should not be detected as Mac
            System.setProperty("os.name", "Windows 10");
            assertFalse("Expected isMac() to return false for 'Windows 10'", EnvUtilForTests.isMac());

            // Case 3: another typical Mac identifier (the implementation checks for the word \"Mac\")
            System.setProperty("os.name", "MacOS");
            assertTrue("Expected isMac() to return true for 'MacOS'", EnvUtilForTests.isMac());

            // Case 4: null or empty os.name should be handled gracefully (treated as not Mac)
            System.clearProperty("os.name");
            assertFalse("Expected isMac() to return false when os.name is not set", EnvUtilForTests.isMac());

        } finally {
            // Restore the original property value (or clear it if it was not set)
            if (originalOsName != null) {
                System.setProperty("os.name", originalOsName);
            } else {
                System.clearProperty("os.name");
            }
        }
    }
}
