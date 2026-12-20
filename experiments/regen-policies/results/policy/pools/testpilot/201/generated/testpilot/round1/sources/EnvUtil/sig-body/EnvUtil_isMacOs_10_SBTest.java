package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class EnvUtil_isMacOs_10_SBTest {

    @Test
    public void testIsMacOs() {
        // Preserve the original value so we can restore it after the test
        String originalOsName = System.getProperty("os.name");
        try {
            // Case 1: macOS should be detected
            System.setProperty("os.name", "Mac OS X");
            assertTrue("Expected isMacOs() to return true for 'Mac OS X'", EnvUtil.isMacOs());

            // Case 2: a non‑mac OS should not be detected
            System.setProperty("os.name", "Windows 10");
            assertFalse("Expected isMacOs() to return false for 'Windows 10'", EnvUtil.isMacOs());

            // Case 3: mixed‑case string containing 'mac' should also be detected
            System.setProperty("os.name", "mAcintosh");
            assertTrue("Expected isMacOs() to return true for 'mAcintosh'", EnvUtil.isMacOs());

            // Case 4: null os.name should be handled gracefully (treated as not mac)
            System.clearProperty("os.name");
            assertFalse("Expected isMacOs() to return false when os.name is not set", EnvUtil.isMacOs());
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
