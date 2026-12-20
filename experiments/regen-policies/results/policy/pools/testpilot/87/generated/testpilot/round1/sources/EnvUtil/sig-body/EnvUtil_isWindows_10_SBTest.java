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
        String original = System.getProperty("os.name");
        try {
            // Positive cases – should return true
            System.setProperty("os.name", "Windows 10");
            assertTrue("Should be Windows when os.name starts with 'Windows'", EnvUtil.isWindows());

            System.setProperty("os.name", "Windows");
            assertTrue("Should be Windows when os.name equals 'Windows'", EnvUtil.isWindows());

            // Negative cases – should return false
            System.setProperty("os.name", "Linux");
            assertFalse("Should not be Windows when os.name is 'Linux'", EnvUtil.isWindows());

            System.setProperty("os.name", "Mac OS X");
            assertFalse("Should not be Windows when os.name is 'Mac OS X'", EnvUtil.isWindows());

            // Case‑sensitivity check
            System.setProperty("os.name", "windows 7");
            assertFalse("Method is case‑sensitive; lower‑case 'windows' should return false", EnvUtil.isWindows());
        } finally {
            // Restore the original property to avoid side effects on other tests
            if (original != null) {
                System.setProperty("os.name", original);
            } else {
                System.clearProperty("os.name");
            }
        }
    }
}
