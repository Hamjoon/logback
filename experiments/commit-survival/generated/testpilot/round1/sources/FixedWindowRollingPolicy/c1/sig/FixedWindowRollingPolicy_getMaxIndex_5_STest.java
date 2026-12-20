package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getMaxIndex_5_STest {

    @Test
    public void testGetMaxIndex() {
        // Create a new instance – no context or start() call is required for getMaxIndex()
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // The default maxIndex defined in FixedWindowRollingPolicy is 7
        assertEquals("Default maxIndex should be 7", 7, policy.getMaxIndex());

        // Change the maxIndex via the public setter and verify the getter reflects the change
        policy.setMaxIndex(10);
        assertEquals("After setting, maxIndex should be 10", 10, policy.getMaxIndex());

        // Setting to zero (edge case) should be reflected as‑is; the class does not enforce a lower bound
        policy.setMaxIndex(0);
        assertEquals("After setting to 0, maxIndex should be 0", 0, policy.getMaxIndex());

        // Negative values are also accepted by the setter (the policy does not validate them here)
        policy.setMaxIndex(-5);
        assertEquals("After setting to -5, maxIndex should be -5", -5, policy.getMaxIndex());
    }
}
