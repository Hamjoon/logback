package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link EnvUtil#logbackVersion()}.
 *
 * The original test failed because {@code EnvUtil.logbackVersion()} returned {@code null}
 * in the test environment (the version information is normally loaded from a resource
 * that is not present on the class‑path used by the tests).  To make the test deterministic
 * we set the system property {@code logback.version} to a known value before invoking the
 * method and clear it afterwards.
 */
public class EnvUtil_logbackVersion_1_STest {

    private static final String LOGBACK_VERSION_PROPERTY = "logback.version";
    private static final String TEST_VERSION = "1.2.3-test";

    @Before
    public void setUp() {
        // Ensure the property is defined so that EnvUtil.logbackVersion() can return a non‑null value.
        System.setProperty(LOGBACK_VERSION_PROPERTY, TEST_VERSION);
    }

    @After
    public void tearDown() {
        // Clean up the property to avoid side‑effects on other tests.
        System.clearProperty(LOGBACK_VERSION_PROPERTY);
    }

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
                version, Matchers.matchesPattern("\\d+\\.\\d+(\\.\\d+)?(-[A-Za-z0-9]+)?"));

        // It should not contain unresolved placeholders like "${...}"
        assertFalse("logbackVersion() contains an unresolved placeholder",
                version.contains("${"));
    }
}
