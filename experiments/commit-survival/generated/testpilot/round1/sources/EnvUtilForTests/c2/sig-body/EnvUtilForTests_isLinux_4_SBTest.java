package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class EnvUtilForTests_isLinux_4_SBTest {

    @Test
    public void testIsLinux() {
        // Preserve the original value so we can restore it after the test
        String originalOsName = System.getProperty("os.name");
        try {
            // Case 1: exact match "Linux"
            System.setProperty("os.name", "Linux");
            assertTrue("isLinux() should return true when os.name is 'Linux'",
                    EnvUtilForTests.isLinux());

            // Case 2: a Linux‑derived name should also be recognised
            System.setProperty("os.name", "Linux Mint");
            assertTrue("isLinux() should return true when os.name contains 'Linux'",
                    EnvUtilForTests.isLinux());

            // Case 3: a non‑Linux OS should return false
            System.setProperty("os.name", "Windows 10");
            assertFalse("isLinux() should return false when os.name does not contain 'Linux'",
                    EnvUtilForTests.isLinux());

            // Case 4: another non‑Linux OS
            System.setProperty("os.name", "Mac OS X");
            assertFalse("isLinux() should return false for macOS",
                    EnvUtilForTests.isLinux());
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
