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
            // Case 1: os.name contains "Linux"
            System.setProperty("os.name", "Linux");
            assertTrue("isLinux() should return true when os.name contains 'Linux'",
                    EnvUtilForTests.isLinux());

            // Case 2: os.name contains "Linux" as part of a longer string
            System.setProperty("os.name", "MyLinuxDistribution");
            assertTrue("isLinux() should return true when os.name contains 'Linux' anywhere",
                    EnvUtilForTests.isLinux());

            // Case 3: os.name does NOT contain "Linux"
            System.setProperty("os.name", "Windows 10");
            assertFalse("isLinux() should return false when os.name does not contain 'Linux'",
                    EnvUtilForTests.isLinux());

            // Case 4: os.name is null (unlikely but defensive)
            System.clearProperty("os.name");
            // System.getProperty returns null, indexOf will throw NPE, but the method
            // as defined will throw NullPointerException; we assert that behavior.
            try {
                EnvUtilForTests.isLinux();
                fail("Expected NullPointerException when os.name is null");
            } catch (NullPointerException expected) {
                // expected path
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
