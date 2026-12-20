package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getMinIndex_6_SBTest {

    @Test
    public void testGetMinIndex() {
        // Create a new policy instance and verify the default minIndex
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        assertEquals("Default minIndex should be 1", 1, policy.getMinIndex());

        // Change the minIndex via the public setter and verify the getter reflects the change
        policy.setMinIndex(5);
        assertEquals("minIndex should reflect the value set via setMinIndex(5)", 5, policy.getMinIndex());

        // Verify that setting the minIndex to zero (an edge case) is also reflected
        policy.setMinIndex(0);
        assertEquals("minIndex should reflect the value set via setMinIndex(0)", 0, policy.getMinIndex());
    }
}
