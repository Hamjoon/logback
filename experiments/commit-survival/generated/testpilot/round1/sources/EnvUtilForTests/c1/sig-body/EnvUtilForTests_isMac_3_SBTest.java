package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class EnvUtilForTests_isMac_3_SBTest {

    @Test
    public void testIsMac() {
        String originalOsName = System.getProperty("os.name");
        try {
            // OS name that contains "Mac" → should be true
            System.setProperty("os.name", "Mac OS X");
            assertTrue("isMac() should return true for 'Mac OS X'", EnvUtilForTests.isMac());

            // OS name that does not contain "Mac" → should be false
            System.setProperty("os.name", "Windows 10");
            assertFalse("isMac() should return false for 'Windows 10'", EnvUtilForTests.isMac());

            // Verify case‑sensitivity: lower‑case "mac" should be false
            System.setProperty("os.name", "macOS");
            assertFalse("isMac() should be case‑sensitive and return false for 'macOS'", EnvUtilForTests.isMac());
        } finally {
            // Restore the original property to avoid side effects on other tests
            if (originalOsName != null) {
                System.setProperty("os.name", originalOsName);
            } else {
                System.clearProperty("os.name");
            }
        }
    }
}
