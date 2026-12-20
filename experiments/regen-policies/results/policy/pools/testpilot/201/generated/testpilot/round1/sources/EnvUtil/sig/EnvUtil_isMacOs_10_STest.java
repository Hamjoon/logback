package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isMacOs_10_STest {

    @Test
    public void testIsMacOs() {
        // Preserve the original value so we can restore it after the test
        String originalOsName = System.getProperty("os.name");

        try {
            // Case 1: macOS identifier should return true
            System.setProperty("os.name", "Mac OS X");
            assertTrue("EnvUtil.isMacOs() should return true for 'Mac OS X'", EnvUtil.isMacOs());

            // Case 2: a non‑mac identifier should return false
            System.setProperty("os.name", "Windows 10");
            assertFalse("EnvUtil.isMacOs() should return false for 'Windows 10'", EnvUtil.isMacOs());

            // Case 3: another mac‑like string (case‑insensitive) should also return true
            System.setProperty("os.name", "macOS");
            assertTrue("EnvUtil.isMacOs() should return true for 'macOS'", EnvUtil.isMacOs());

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
