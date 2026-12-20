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
            // Scenario 1: Simulate a Windows OS
            System.setProperty("os.name", "Windows 10");
            assertTrue("isWindows() should return true for Windows OS", EnvUtilForTests.isWindows());

            // Scenario 2: Simulate a non‑Windows OS
            System.setProperty("os.name", "Linux");
            assertFalse("isWindows() should return false for non‑Windows OS", EnvUtilForTests.isWindows());

            // Scenario 3: Edge case – property contains the word "Windows" somewhere else
            System.setProperty("os.name", "MyWindowsMachine");
            assertTrue("isWindows() should return true when 'Windows' appears anywhere in the name", EnvUtilForTests.isWindows());

            // Scenario 4: Edge case – property does not contain the word Windows at all
            System.setProperty("os.name", "Mac OS X");
            assertFalse("isWindows() should return false when 'Windows' is absent", EnvUtilForTests.isWindows());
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
