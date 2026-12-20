package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

public class EnvUtil_logbackVersion_1_SBDTest {

    @Test
    public void testLogbackVersion() {
        // Mock the static method logbackVersionByModule() to return a known value.
        try (MockedStatic<EnvUtil> mocked = Mockito.mockStatic(EnvUtil.class, Mockito.CALLS_REAL_METHODS)) {
            mocked.when(EnvUtil::logbackVersionByModule).thenReturn("1.2.3-test");

            // Call the method under test.
            String version = EnvUtil.logbackVersion();

            // Verify that the stubbed value is returned.
            assertEquals("1.2.3-test", version);

            // Ensure that the static helper was indeed invoked.
            mocked.verify(EnvUtil::logbackVersionByModule);
        }
    }
}
