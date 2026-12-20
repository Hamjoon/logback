package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getMaxWindowSize_2_SDTest {

    /**
     * A tiny concrete subclass that exposes the protected {@code getMaxWindowSize()}
     * method as a public one so that it can be exercised from a test.
     */
    private static class ExposedFixedWindowRollingPolicy extends FixedWindowRollingPolicy {
        int publicGetMaxWindowSize() {
            return super.getMaxWindowSize();
        }
    }

    @Test
    public void testGetMaxWindowSize() {
        ExposedFixedWindowRollingPolicy policy = new ExposedFixedWindowRollingPolicy();

        // The default value is implementation‑specific; just verify that it is a positive number.
        int defaultSize = policy.publicGetMaxWindowSize();
        assertTrue("Default max window size should be positive", defaultSize > 0);

        // Change the max index (which internally changes the window size) and verify that the
        // exposed method reflects the new value.
        policy.setMaxIndex(3);
        assertEquals("After setting maxIndex to 3, max window size should be 3",
                3, policy.publicGetMaxWindowSize());

        // Another arbitrary value.
        policy.setMaxIndex(10);
        assertEquals("After setting maxIndex to 10, max window size should be 10",
                10, policy.publicGetMaxWindowSize());
    }
}
