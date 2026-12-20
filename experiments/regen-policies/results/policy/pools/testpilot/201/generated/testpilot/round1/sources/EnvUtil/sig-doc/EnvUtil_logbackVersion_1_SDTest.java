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

        // The version should either be null (if unavailable) or match a typical
        // semantic version pattern like "1.2" or "1.2.3".
        assertThat(
                "logbackVersion() should return null or a version string",
                version,
                Matchers.anyOf(
                        Matchers.nullValue(),
                        Matchers.matchesPattern("\\d+\\.\\d+(\\.\\d+)?")
                )
        );
    }
}
