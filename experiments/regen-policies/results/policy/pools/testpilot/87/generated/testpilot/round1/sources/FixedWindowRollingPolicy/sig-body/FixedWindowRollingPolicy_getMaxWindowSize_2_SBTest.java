package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link FixedWindowRollingPolicy#getMaxWindowSize()}.
 * The method is protected, so we expose it via a subclass.
 */
public class FixedWindowRollingPolicy_getMaxWindowSize_2_SBTest {

    /**
     * Subclass that makes the protected {@code getMaxWindowSize()} method public.
     */
    private static class TestableFixedWindowRollingPolicy extends FixedWindowRollingPolicy {
        public int getMaxWindowSizePublic() {
            return super.getMaxWindowSize();
        }
    }

    @Test
    public void testGetMaxWindowSize() throws Exception {
        // Arrange: create an instance of the testable subclass
        TestableFixedWindowRollingPolicy policy = new TestableFixedWindowRollingPolicy();

        // Act: invoke the public wrapper that delegates to the protected method
        int actual = policy.getMaxWindowSizePublic();

        // Retrieve the expected constant value via reflection
        Field maxWindowSizeField = FixedWindowRollingPolicy.class.getDeclaredField("MAX_WINDOW_SIZE");
        maxWindowSizeField.setAccessible(true);
        int expected = (int) maxWindowSizeField.get(null); // static field, instance is null

        // Assert: the method should return the same value as the constant
        assertEquals("FixedWindowRollingPolicy#getMaxWindowSize() should return the value of MAX_WINDOW_SIZE",
                expected, actual);
    }
}
