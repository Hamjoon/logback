package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class EnvUtilForTests_isWindows_2_SBTest {

    @Test
    public void testIsWindows() {
        // Preserve the original os.name property so we can restore it after the test
        String originalOsName = System.getProperty("os.name");
        try {
            // Simulate a Windows environment
            System.setProperty("os.name", "Windows 10");
            assertTrue("Expected isWindows() to return true for 'Windows 10'", EnvUtilForTests.isWindows());

            // Simulate a non‑Windows environment
            System.setProperty("os.name", "Linux");
            assertFalse("Expected isWindows() to return false for 'Linux'", EnvUtilForTests.isWindows());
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
