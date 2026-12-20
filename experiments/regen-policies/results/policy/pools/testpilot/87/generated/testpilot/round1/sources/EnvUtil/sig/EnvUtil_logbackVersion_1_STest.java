package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test class for {@link EnvUtil#logbackVersion()}.
 */
public class EnvUtil_logbackVersion_1_STest {

    @Test
    public void testLogbackVersion() {
        // Exercise the method under test
        String version = EnvUtil.logbackVersion();

        // Basic sanity checks
        assertNotNull("logbackVersion() must not return null", version);
        assertFalse("logbackVersion() must not return an empty string", version.trim().isEmpty());

        // Verify that the returned string looks like a version identifier (e.g., 1.2.3, 1.2.3-SNAPSHOT)
        String versionPattern = "^\\d+(\\.\\d+)*.*$";
        assertTrue("logbackVersion() should match a version pattern", version.matches(versionPattern));

        // Optional: use Hamcrest for a more expressive assertion
        assertThat("Version string should start with a digit", version, Matchers.matchesPattern("^\\d"));
    }
}
