package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import org.junit.Assume;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link EnvUtil#logbackVersion()}.
 *
 * <p>
 * In a development environment (e.g. when the tests are run from an IDE or from the
 * source tree) {@code EnvUtil.logbackVersion()} may return {@code null} because the
 * Logback classes are not loaded from a packaged JAR that contains the version
 * information.  In such a case the test is not applicable, so we use {@link Assume}
 * to skip the assertions rather than fail.
 * </p>
 */
public class EnvUtil_logbackVersion_1_SDTest {

    @Test
    public void testLogbackVersion() {
        // Exercise the method under test
        String version = EnvUtil.logbackVersion();

        // If the version is null we are probably not running from a packaged jar.
        // Skip the test in that situation instead of failing.
        Assume.assumeNotNull(version);

        // The version string should be present in a properly packaged Logback jar
        assertNotNull("logbackVersion() should return a non‑null value", version);

        // Verify that the version follows the conventional Maven version pattern,
        // e.g. "1.2.3" or "1.2"
        assertThat("Version string should match the pattern major.minor[.patch]",
                version, Matchers.matchesPattern("\\d+\\.\\d+(\\.\\d+)?"));
    }
}
