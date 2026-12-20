package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtilForTests_isMac_3_SBTest {

    @Test
    public void testIsMac() {
        // Preserve the original os.name property so we can restore it after the test
        String originalOsName = System.getProperty("os.name");
        try {
            // Simulate a Mac environment
            System.setProperty("os.name", "Mac OS X");
            assertTrue("isMac() should return true for a Mac OS name", EnvUtilForTests.isMac());

            // Simulate a non‑Mac environment
            System.setProperty("os.name", "Windows 10");
            assertFalse("isMac() should return false for a non‑Mac OS name", EnvUtilForTests.isMac());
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
