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
        // Preserve the original os.name property so we can restore it after the test
        String originalOsName = System.getProperty("os.name");
        try {
            // Case 1: Exact match "Linux"
            System.setProperty("os.name", "Linux");
            assertTrue("Expected isLinux() to be true for os.name='Linux'", EnvUtilForTests.isLinux());

            // Case 2: Non‑Linux OS
            System.setProperty("os.name", "Windows 10");
            assertFalse("Expected isLinux() to be false for os.name='Windows 10'", EnvUtilForTests.isLinux());

            // Case 3: Linux name embedded in a longer string
            System.setProperty("os.name", "MyLinuxOS");
            assertTrue("Expected isLinux() to be true for os.name='MyLinuxOS'", EnvUtilForTests.isLinux());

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
