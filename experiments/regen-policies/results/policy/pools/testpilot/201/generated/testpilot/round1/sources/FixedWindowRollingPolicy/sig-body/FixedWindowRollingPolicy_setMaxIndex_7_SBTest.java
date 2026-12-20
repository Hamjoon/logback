package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_setMaxIndex_7_SBTest {

    @Test
    public void testSetMaxIndex() {
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // Verify the default value (as defined in FixedWindowRollingPolicy source)
        int defaultMaxIndex = policy.getMaxIndex();
        assertTrue("Default maxIndex should be positive", defaultMaxIndex > 0);

        // Change to a typical value and verify
        policy.setMaxIndex(10);
        assertEquals("maxIndex should be updated to 10", 10, policy.getMaxIndex());

        // Change to zero (edge case) and verify
        policy.setMaxIndex(0);
        assertEquals("maxIndex should be updated to 0", 0, policy.getMaxIndex());

        // Change to a large value and verify
        policy.setMaxIndex(Integer.MAX_VALUE);
        assertEquals("maxIndex should be updated to Integer.MAX_VALUE",
                Integer.MAX_VALUE, policy.getMaxIndex());
    }
}
