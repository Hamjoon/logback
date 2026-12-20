package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class EnvUtilForTests_isMac_3_STest {

    @Test
    public void testIsMac() {
        // Preserve the original os.name property so we can restore it after the test
        String originalOsName = System.getProperty("os.name");
        try {
            // Case 1: macOS should be detected as true
            System.setProperty("os.name", "Mac OS X");
            assertThat("EnvUtilForTests.isMac() should return true on macOS",
                    EnvUtilForTests.isMac(), Matchers.is(true));

            // Case 2: a non‑mac OS should be detected as false
            System.setProperty("os.name", "Windows 10");
            assertThat("EnvUtilForTests.isMac() should return false on non‑mac OS",
                    EnvUtilForTests.isMac(), Matchers.is(false));

            // Case 3: another mac‑like string (e.g., "macOS") should also be true
            System.setProperty("os.name", "macOS");
            assertThat("EnvUtilForTests.isMac() should return true on macOS variants",
                    EnvUtilForTests.isMac(), Matchers.is(true));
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
