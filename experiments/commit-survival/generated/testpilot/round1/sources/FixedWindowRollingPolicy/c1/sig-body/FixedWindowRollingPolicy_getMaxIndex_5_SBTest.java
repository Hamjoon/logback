package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getMaxIndex_5_SBTest {

    @Test
    public void testGetMaxIndex() {
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // Verify the default maxIndex (Logback's FixedWindowRollingPolicy defaults to 7)
        int defaultMax = policy.getMaxIndex();
        assertEquals("Default maxIndex should be 7", 7, defaultMax);

        // Change the maxIndex and verify the getter reflects the new value
        policy.setMaxIndex(3);
        assertEquals("After setting, maxIndex should be 3", 3, policy.getMaxIndex());

        // Another boundary test: set to a larger value
        policy.setMaxIndex(10);
        assertEquals("After setting, maxIndex should be 10", 10, policy.getMaxIndex());
    }
}
