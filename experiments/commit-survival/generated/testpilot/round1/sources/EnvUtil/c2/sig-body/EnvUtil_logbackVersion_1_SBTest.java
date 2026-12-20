package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

public class EnvUtil_logbackVersion_1_SBTest {

    @Test
    public void testLogbackVersion() {
        // Use a MockedStatic that calls real methods unless we stub them.
        try (MockedStatic<EnvUtil> mocked = Mockito.mockStatic(EnvUtil.class, Mockito.CALLS_REAL_METHODS)) {

            // -----------------------------------------------------------------
            // 1️⃣  When a module version is supplied, the method must return it
            // -----------------------------------------------------------------
            mocked.when(EnvUtil::logbackVersionByModule).thenReturn("7.8.9");
            String version = EnvUtil.logbackVersion();
            assertEquals("7.8.9", version);

            // -----------------------------------------------------------------
            // 2️⃣  When the module version is null, the method falls back to the
            //     package implementation version. In the test environment the
            //     package has no implementation version, so the expected result
            //     is null.
            // -----------------------------------------------------------------
            mocked.when(EnvUtil::logbackVersionByModule).thenReturn(null);
            String fallback = EnvUtil.logbackVersion();
            assertNull(fallback);
        }
    }
}
