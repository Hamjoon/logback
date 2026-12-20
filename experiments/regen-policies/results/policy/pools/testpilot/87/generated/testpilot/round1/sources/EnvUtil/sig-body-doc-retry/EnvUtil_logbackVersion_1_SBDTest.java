package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link EnvUtil#logbackVersion()}.
 *
 * The test verifies that {@code logbackVersion()} never returns {@code null}.
 * This avoids the need to mock the private static method {@code logbackVersionByModule()},
 * which cannot be accessed directly from a test class.
 */
public class EnvUtil_logbackVersion_1_SBDTest {

    @Test
    public void testLogbackVersionReturnsNonNull() {
        // Act: invoke the method under test.
        String result = EnvUtil.logbackVersion();

        // Assert: the result must not be null (it will be the module version,
        // the package implementation version, or a fallback such as "UNKNOWN").
        assertNotNull("EnvUtil.logbackVersion() should never return null", result);
    }
}
