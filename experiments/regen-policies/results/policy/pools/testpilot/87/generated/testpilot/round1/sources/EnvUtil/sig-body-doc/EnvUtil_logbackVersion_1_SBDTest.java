package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * Tests for {@link EnvUtil#logbackVersion()}.
 *
 * The test verifies that when {@code EnvUtil.logbackVersionByModule()} returns a
 * non‑null value, {@code logbackVersion()} returns exactly that value, bypassing
 * the fallback logic that reads the package implementation version.
 */
public class EnvUtil_logbackVersion_1_SBDTest {

    @Test
    public void testLogbackVersion() {
        // Arrange: mock the static method logbackVersionByModule() to return a known version.
        try (MockedStatic<EnvUtil> mocked = Mockito.mockStatic(EnvUtil.class)) {
            mocked.when(EnvUtil::logbackVersionByModule).thenReturn("9.9.9-MOCK");

            // Act: invoke the method under test.
            String result = EnvUtil.logbackVersion();

            // Assert: the result must be the mocked module version.
            assertEquals("9.9.9-MOCK", result);
        }
    }
}
