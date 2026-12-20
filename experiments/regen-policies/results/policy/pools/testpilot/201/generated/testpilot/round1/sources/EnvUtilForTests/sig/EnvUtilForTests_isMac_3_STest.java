package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link EnvUtilForTests#isMac()}.
 */
public class EnvUtilForTests_isMac_3_STest {

    @Test
    public void testIsMac() {
        // Preserve the original value so we can restore it after the test
        String originalOsName = System.getProperty("os.name");

        try {
            // Case 1: macOS should be detected as Mac
            System.setProperty("os.name", "Mac OS X");
            assertTrue("isMac() should return true for 'Mac OS X'", EnvUtilForTests.isMac());

            // Case 2: a non‑Mac OS should not be detected as Mac
            System.setProperty("os.name", "Windows 10");
            assertFalse("isMac() should return false for 'Windows 10'", EnvUtilForTests.isMac());

            // Case 3: another Mac‑like string (case‑insensitive) should also be true
            System.setProperty("os.name", "macOS");
            assertTrue("isMac() should be case‑insensitive and return true for 'macOS'", EnvUtilForTests.isMac());

            // Case 4: null OS name should be handled gracefully (expected false)
            System.clearProperty("os.name");
            assertFalse("isMac() should return false when os.name is not set", EnvUtilForTests.isMac());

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
