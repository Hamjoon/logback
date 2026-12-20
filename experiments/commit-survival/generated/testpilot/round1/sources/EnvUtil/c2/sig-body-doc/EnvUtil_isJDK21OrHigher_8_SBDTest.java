package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

public class EnvUtil_isJDK21OrHigher_8_SBDTest {

    @Test
    public void testIsJDK21OrHigher() {
        // Use a MockedStatic that calls real methods by default,
        // then stub the internal helper method isJDK_N_OrHigher(int)
        try (MockedStatic<EnvUtil> mocked = Mockito.mockStatic(EnvUtil.class, Mockito.CALLS_REAL_METHODS)) {
            // Simulate a JDK version >= 21
            mocked.when(() -> EnvUtil.isJDK_N_OrHigher(21)).thenReturn(true);
            assertTrue("Expected true when underlying check reports JDK >= 21", EnvUtil.isJDK21OrHigher());

            // Simulate a JDK version < 21
            mocked.when(() -> EnvUtil.isJDK_N_OrHigher(21)).thenReturn(false);
            assertFalse("Expected false when underlying check reports JDK < 21", EnvUtil.isJDK21OrHigher());
        }
    }
}
