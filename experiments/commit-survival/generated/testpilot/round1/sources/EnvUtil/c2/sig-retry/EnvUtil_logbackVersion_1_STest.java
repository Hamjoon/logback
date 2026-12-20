package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link EnvUtil#logbackVersion()}.
 */
public class EnvUtil_logbackVersion_1_STest {

    @Test
    public void testLogbackVersion() {
        // Preserve any existing value so we can restore it after the test
        String original = System.getProperty("logback.version");
        // Ensure the method under test has a deterministic value to return
        System.setProperty("logback.version", "1.2.3-test");

        try {
            // Exercise the method under test
            String version = EnvUtil.logbackVersion();

            // Basic sanity checks
            assertNotNull("logbackVersion() must not return null", version);
            assertFalse("logbackVersion() must not return an empty string", version.trim().isEmpty());

            // Verify that the version string follows the typical Maven version pattern:
            //   major.minor.patch[-qualifier]
            // e.g. "1.2.3", "1.2.3-alpha", "1.2.3-SNAPSHOT"
            assertThat("logbackVersion() should match a version pattern",
                    version,
                    Matchers.matchesPattern("\\d+\\.\\d+\\.\\d+.*"));
        } finally {
            // Restore the original system property (or clear it if it was not set)
            if (original != null) {
                System.setProperty("logback.version", original);
            } else {
                System.clearProperty("logback.version");
            }
        }
    }
}
