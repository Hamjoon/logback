package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class EnvUtil_isWindows_11_SBTest {

    @Test
    public void testIsWindows() {
        // Preserve the original value so we can restore it after the test.
        String originalOsName = System.getProperty("os.name");
        try {
            // Scenario 1: Windows OS name (should return true)
            System.setProperty("os.name", "Windows 10");
            assertTrue("Expected true for OS name starting with 'Windows'", EnvUtil.isWindows());

            // Scenario 2: Non‑Windows OS name (should return false)
            System.setProperty("os.name", "Linux");
            assertFalse("Expected false for non‑Windows OS name", EnvUtil.isWindows());

            // Scenario 3: Another Windows variant (still true)
            System.setProperty("os.name", "WindowsServer");
            assertTrue("Expected true for OS name starting with 'Windows'", EnvUtil.isWindows());

            // Scenario 4: Mac OS X (should return false)
            System.setProperty("os.name", "Mac OS X");
            assertFalse("Expected false for non‑Windows OS name", EnvUtil.isWindows());
        } finally {
            // Restore the original property value to avoid side effects on other tests.
            if (originalOsName != null) {
                System.setProperty("os.name", originalOsName);
            } else {
                System.clearProperty("os.name");
            }
        }
    }
}
