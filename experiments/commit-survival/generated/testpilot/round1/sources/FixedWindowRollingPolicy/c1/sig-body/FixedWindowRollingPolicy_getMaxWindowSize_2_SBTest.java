package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test for {@link FixedWindowRollingPolicy#getMaxWindowSize()}.
 */
public class FixedWindowRollingPolicy_getMaxWindowSize_2_SBTest {

    /**
     * Subclass that exposes the protected {@code getMaxWindowSize()} method as public.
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

        // Act: invoke the exposed method
        int actual = policy.getMaxWindowSizePublic();

        // Retrieve the expected constant value via reflection
        Field maxWindowSizeField = FixedWindowRollingPolicy.class.getDeclaredField("MAX_WINDOW_SIZE");
        maxWindowSizeField.setAccessible(true);
        int expected = (int) maxWindowSizeField.get(null); // static field, so null instance

        // Assert: the method returns the same value as the constant
        assertEquals("FixedWindowRollingPolicy#getMaxWindowSize() should return the MAX_WINDOW_SIZE constant",
                expected, actual);
    }
}
