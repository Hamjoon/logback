package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EnvUtil_logbackVersion_1_SBDTest {

    @Test
    public void testLogbackVersion() {
        // Exercise the method under test
        String version = EnvUtil.logbackVersion();

        // The method may legitimately return null (e.g., when no version information is available)
        // or a non‑empty version string that follows the typical “major.minor[.patch]” pattern.
        // We assert that the result conforms to one of these expectations.
        assertThat("logbackVersion() should return null or a version string",
                version,
                anyOf(
                        nullValue(),
                        matchesPattern("\\d+\\.\\d+(\\.\\d+)?")
                ));
    }
}
