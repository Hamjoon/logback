package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class EnvUtil_isWindows_10_SBTest {

    @Test
    public void testIsWindows() {
        String originalOsName = System.getProperty("os.name");
        try {
            // Positive cases – should return true
            System.setProperty("os.name", "Windows 10");
            assertTrue("Expected true for 'Windows 10'", EnvUtil.isWindows());

            System.setProperty("os.name", "Windows Server 2019");
            assertTrue("Expected true for 'Windows Server 2019'", EnvUtil.isWindows());

            // Negative cases – should return false
            System.setProperty("os.name", "Linux");
            assertFalse("Expected false for 'Linux'", EnvUtil.isWindows());

            System.setProperty("os.name", "Mac OS X");
            assertFalse("Expected false for 'Mac OS X'", EnvUtil.isWindows());
        } finally {
            // Restore original property to avoid side‑effects for other tests
            if (originalOsName != null) {
                System.setProperty("os.name", originalOsName);
            } else {
                System.clearProperty("os.name");
            }
        }
    }
}
