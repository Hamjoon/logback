package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtilForTests_isMac_3_STest {

    @Test
    public void testIsMac() {
        // Preserve the original os.name property so we can restore it after the test.
        String originalOsName = System.getProperty("os.name");
        try {
            // 1. Simulate a Mac OS environment.
            System.setProperty("os.name", "Mac OS X");
            assertTrue("isMac() should return true when os.name contains \"Mac\"",
                    EnvUtilForTests.isMac());

            // 2. Simulate a non‑Mac environment (Windows).
            System.setProperty("os.name", "Windows 10");
            assertFalse("isMac() should return false for Windows platforms",
                    EnvUtilForTests.isMac());

            // 3. Simulate another non‑Mac environment (Linux).
            System.setProperty("os.name", "Linux");
            assertFalse("isMac() should return false for Linux platforms",
                    EnvUtilForTests.isMac());

            // 4. Verify that the check is case‑sensitive (e.g., \"macOS\" should be false).
            // The original implementation looks for the substring \"Mac\" with exact case.
            System.setProperty("os.name", "macOS");
            assertFalse("isMac() should be case‑sensitive and return false for \"macOS\"",
                    EnvUtilForTests.isMac());

            // 5. Verify that a capitalised variant still works (e.g., \"MacOS\").
            System.setProperty("os.name", "MacOS");
            assertTrue("isMac() should return true for \"MacOS\" (contains \"Mac\")",
                    EnvUtilForTests.isMac());
        } finally {
            // Restore the original property value (or clear it if it was not set).
            if (originalOsName != null) {
                System.setProperty("os.name", originalOsName);
            } else {
                System.clearProperty("os.name");
            }
        }
    }
}
