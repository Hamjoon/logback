package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link EnvUtil#isJDK5()}.
 *
 * The test temporarily changes the {@code java.version} system property to
 * simulate different runtime versions and verifies that {@code isJDK5()}
 * returns the expected result.
 */
public class EnvUtil_isJDK5_3_STest {

    @Test
    public void testIsJDK5() {
        // Preserve the original property so we can restore it after the test.
        String originalVersion = System.getProperty("java.version");
        try {
            // Simulate a JDK 5 runtime.
            System.setProperty("java.version", "1.5.0_22");
            assertTrue("EnvUtil.isJDK5() should be true for version 1.5.x", EnvUtil.isJDK5());

            // Simulate a non‑JDK 5 runtime (Java 8).
            System.setProperty("java.version", "1.8.0_292");
            assertFalse("EnvUtil.isJDK5() should be false for version 1.8.x", EnvUtil.isJDK5());

            // Simulate a newer Java version (Java 11) which uses the new version string format.
            System.setProperty("java.version", "11.0.2");
            assertFalse("EnvUtil.isJDK5() should be false for version 11.x", EnvUtil.isJDK5());

            // Simulate a malformed version string – should safely return false.
            System.setProperty("java.version", "bogus");
            assertFalse("EnvUtil.isJDK5() should be false for malformed version strings", EnvUtil.isJDK5());

        } finally {
            // Restore the original property (or clear it if it was not set).
            if (originalVersion != null) {
                System.setProperty("java.version", originalVersion);
            } else {
                System.clearProperty("java.version");
            }
        }
    }
}
