package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtilForTests_isMac_3_SBTest {

    @Test
    public void testIsMac() {
        String originalOsName = System.getProperty("os.name");
        try {
            // Simulate a Mac OS
            System.setProperty("os.name", "Mac OS X");
            assertTrue("isMac() should return true when os.name contains 'Mac'", EnvUtilForTests.isMac());

            // Simulate a non‑Mac OS
            System.setProperty("os.name", "Windows 10");
            assertFalse("isMac() should return false when os.name does not contain 'Mac'", EnvUtilForTests.isMac());
        } finally {
            // Restore original property to avoid side effects on other tests
            if (originalOsName != null) {
                System.setProperty("os.name", originalOsName);
            } else {
                System.clearProperty("os.name");
            }
        }
    }
}
