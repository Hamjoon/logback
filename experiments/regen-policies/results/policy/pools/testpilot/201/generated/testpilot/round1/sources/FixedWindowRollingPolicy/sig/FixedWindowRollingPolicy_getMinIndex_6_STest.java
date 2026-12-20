package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getMinIndex_6_STest {

    @Test
    public void testGetMinIndex() {
        // Create a new instance of the policy.
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // By default Logback uses 1 as the minimum index.
        assertEquals("Default minIndex should be 1", 1, policy.getMinIndex());

        // Change the minimum index and verify the getter reflects the change.
        policy.setMinIndex(5);
        assertEquals("After setting, minIndex should be 5", 5, policy.getMinIndex());

        // Change it again to a different value to ensure mutability works.
        policy.setMinIndex(2);
        assertEquals("After resetting, minIndex should be 2", 2, policy.getMinIndex());
    }
}
