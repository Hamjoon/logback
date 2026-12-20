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
            // Simulate a macOS environment
            System.setProperty("os.name", "Mac OS X");
            assertTrue("Expected isMac() to return true for 'Mac OS X'", EnvUtilForTests.isMac());

            // Simulate a non‑mac environment
            System.setProperty("os.name", "Windows 10");
            assertFalse("Expected isMac() to return false for 'Windows 10'", EnvUtilForTests.isMac());
        } finally {
            // Restore the original system property to avoid side effects on other tests
            if (originalOsName != null) {
                System.setProperty("os.name", originalOsName);
            } else {
                System.clearProperty("os.name");
            }
        }
    }
}
