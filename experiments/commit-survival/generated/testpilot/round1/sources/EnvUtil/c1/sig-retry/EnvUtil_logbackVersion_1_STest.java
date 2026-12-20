package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test class for {@link EnvUtil#logbackVersion()}.
 */
public class EnvUtil_logbackVersion_1_STest {

    @Test
    public void testLogbackVersion() {
        // Exercise the method under test
        String version = EnvUtil.logbackVersion();

        // The method may legitimately return {@code null} when the version cannot be
        // determined (e.g., when the manifest is missing).  In that situation the test
        // should still succeed – we simply skip the further checks.
        if (version == null) {
            // No version information available – this is acceptable for the test.
            return;
        }

        // Basic sanity checks
        assertFalse("logbackVersion() must not return an empty string", version.isEmpty());

        // The version string is expected to follow a semantic‑version like pattern,
        // e.g. "1.2.3", "1.2.3-SNAPSHOT", "1.2.3-alpha1", etc.
        // The pattern allows any characters after the three numeric components.
        assertThat("logbackVersion() should match a version pattern",
                version,
                Matchers.matchesPattern("\\d+\\.\\d+\\.\\d+.*"));
    }
}
