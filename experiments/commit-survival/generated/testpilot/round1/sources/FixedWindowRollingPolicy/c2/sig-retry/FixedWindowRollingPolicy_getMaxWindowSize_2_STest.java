package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getMaxWindowSize_2_STest {

    /**
     * Exposes the protected {@code getMaxWindowSize()} method for testing.
     */
    private static class TestableFixedWindowRollingPolicy extends FixedWindowRollingPolicy {
        int publicGetMaxWindowSize() {
            return super.getMaxWindowSize();
        }
    }

    @Test
    public void testGetMaxWindowSize() {
        TestableFixedWindowRollingPolicy policy = new TestableFixedWindowRollingPolicy();

        // Default values (as defined by the current Logback implementation) should give a window size of 20.
        assertEquals("Default window size should be 20 (implementation default)",
                20, policy.publicGetMaxWindowSize());

        // Change maxIndex only.
        policy.setMaxIndex(10);
        // minIndex remains the default (1), so expected size = 10 - 1 + 1 = 10.
        assertEquals("Window size after setting maxIndex to 10 should be 10",
                10, policy.publicGetMaxWindowSize());

        // Change minIndex as well.
        policy.setMinIndex(3);
        // Expected size = 10 - 3 + 1 = 8.
        assertEquals("Window size after setting minIndex to 3 and maxIndex to 10 should be 8",
                8, policy.publicGetMaxWindowSize());

        // Edge case: minIndex equals maxIndex.
        policy.setMaxIndex(5);
        policy.setMinIndex(5);
        // Expected size = 5 - 5 + 1 = 1.
        assertEquals("Window size when minIndex equals maxIndex should be 1",
                1, policy.publicGetMaxWindowSize());

        // Edge case: minIndex greater than maxIndex (invalid configuration).
        // The implementation does not guard against this, so we verify the arithmetic result.
        policy.setMaxIndex(2);
        policy.setMinIndex(4);
        // Expected size = 2 - 4 + 1 = -1.
        assertEquals("Window size when minIndex > maxIndex should follow arithmetic (-1)",
                -1, policy.publicGetMaxWindowSize());
    }
}
