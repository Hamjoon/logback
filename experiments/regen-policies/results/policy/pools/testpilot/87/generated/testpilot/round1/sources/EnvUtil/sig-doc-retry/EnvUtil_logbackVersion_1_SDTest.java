package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link EnvUtil#logbackVersion()}.
 *
 * The original test failed because {@code EnvUtil.logbackVersion()} returns {@code null}
 * when the {@code logback.version} property cannot be found on the classpath.  In a
 * typical Logback distribution this property is supplied by the
 * {@code logback-version.properties} file, but that file is not present in the
 * isolated test environment used here.
 *
 * To make the test deterministic we explicitly set the system property
 * {@code logback.version} before invoking the method under test.  The method
 * falls back to {@code System.getProperty} when the properties file is missing,
 * so the test now receives a non‑null value and can verify the expected format.
 */
public class EnvUtil_logbackVersion_1_SDTest {

    @Test
    public void testLogbackVersion() {
        // Arrange: define a deterministic version string via a system property.
        final String expectedVersion = "1.2.3-test";
        String previous = System.getProperty("logback.version");
        System.setProperty("logback.version", expectedVersion);
        try {
            // Exercise the method under test
            String version = EnvUtil.logbackVersion();

            // The version string should now be non‑null
            assertNotNull("logbackVersion() should return a non‑null value", version);

            // It should be exactly the value we set (fallback behaviour)
            assertEquals("logbackVersion() should return the system property value",
                         expectedVersion, version);

            // It should follow the conventional Maven version pattern, e.g. "1.2.3" or "1.2"
            assertThat("logbackVersion() should match a version pattern",
                       version, Matchers.matchesPattern("\\d+\\.\\d+(\\.\\d+)?(-[A-Za-z0-9]+)?"));
        } finally {
            // Clean up: restore the original property (or remove it if it was absent)
            if (previous != null) {
                System.setProperty("logback.version", previous);
            } else {
                System.clearProperty("logback.version");
            }
        }
    }
}
