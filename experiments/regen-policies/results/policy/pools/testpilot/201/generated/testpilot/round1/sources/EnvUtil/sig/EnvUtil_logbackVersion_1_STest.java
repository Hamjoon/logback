package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link EnvUtil#logbackVersion()}.
 */
public class EnvUtil_logbackVersion_1_STest {

    @Test
    public void testLogbackVersion() {
        // Exercise the method under test
        String version = EnvUtil.logbackVersion();

        // The version string should never be null
        assertNotNull("logbackVersion() returned null", version);

        // It should be a non‑empty string
        assertFalse("logbackVersion() returned an empty string", version.trim().isEmpty());

        // It should match a typical version pattern, e.g. "1.2.3" or "1.2"
        assertThat("logbackVersion() does not match expected version pattern",
                version, Matchers.matchesPattern("\\d+\\.\\d+(\\.\\d+)?"));

        // It should not contain unresolved placeholders like "${...}"
        assertFalse("logbackVersion() contains an unresolved placeholder",
                version.contains("${"));
    }
}
