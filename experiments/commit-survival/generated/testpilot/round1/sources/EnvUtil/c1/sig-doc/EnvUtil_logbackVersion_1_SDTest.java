package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link EnvUtil#logbackVersion()}.
 */
public class EnvUtil_logbackVersion_1_SDTest {

    @Test
    public void testLogbackVersion() {
        // Exercise the method under test
        String version = EnvUtil.logbackVersion();

        // The version string should be present in a properly packaged Logback jar
        assertNotNull("logbackVersion() should return a non‑null value", version);

        // Verify that the version follows the conventional Maven version pattern, e.g. "1.2.3" or "1.2"
        assertThat("Version string should match the pattern major.minor[.patch]",
                version, Matchers.matchesPattern("\\d+\\.\\d+(\\.\\d+)?"));
    }
}
