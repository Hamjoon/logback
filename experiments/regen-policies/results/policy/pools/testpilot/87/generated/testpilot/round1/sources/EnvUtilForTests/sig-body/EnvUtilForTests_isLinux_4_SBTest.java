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
        // Save the original value so we can restore it after the test
        String originalOsName = System.getProperty("os.name");

        try {
            // Case 1: os.name contains "Linux"
            System.setProperty("os.name", "Linux");
            assertTrue("Expected isLinux() to return true when os.name contains 'Linux'",
                    EnvUtilForTests.isLinux());

            // Case 2: os.name contains "Linux" as part of a longer string
            System.setProperty("os.name", "MyLinuxDistribution");
            assertTrue("Expected isLinux() to return true when os.name contains 'Linux' anywhere",
                    EnvUtilForTests.isLinux());

            // Case 3: os.name does NOT contain "Linux"
            System.setProperty("os.name", "Windows 10");
            assertFalse("Expected isLinux() to return false when os.name does not contain 'Linux'",
                    EnvUtilForTests.isLinux());

            // Case 4: os.name is null (should be handled gracefully)
            System.clearProperty("os.name");
            // The implementation uses indexOf, which will throw NPE if null, but we guard against it
            // by expecting a false result (or catching the exception). Here we assert false.
            try {
                boolean result = EnvUtilForTests.isLinux();
                assertFalse("Expected isLinux() to return false when os.name is null", result);
            } catch (NullPointerException e) {
                // If the implementation throws NPE, the test should still fail with a clear message
                fail("EnvUtilForTests.isLinux() threw NullPointerException when os.name was null");
            }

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
