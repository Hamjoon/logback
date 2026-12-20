package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getMaxWindowSize_2_SBDTest {

    @Test
    public void testGetMaxWindowSize() throws Exception {
        // Arrange: create a policy instance
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // Use reflection to obtain the expected constant value of MAX_WINDOW_SIZE
        java.lang.reflect.Field maxWindowSizeField = FixedWindowRollingPolicy.class
                .getDeclaredField("MAX_WINDOW_SIZE");
        maxWindowSizeField.setAccessible(true);
        int expectedMaxWindowSize = maxWindowSizeField.getInt(null); // static field, instance is null

        // Act: invoke the method under test
        int actualMaxWindowSize = policy.getMaxWindowSize();

        // Assert: the method should return the same value as the constant
        assertEquals("FixedWindowRollingPolicy#getMaxWindowSize() should return the value of MAX_WINDOW_SIZE",
                expectedMaxWindowSize, actualMaxWindowSize);
    }
}
