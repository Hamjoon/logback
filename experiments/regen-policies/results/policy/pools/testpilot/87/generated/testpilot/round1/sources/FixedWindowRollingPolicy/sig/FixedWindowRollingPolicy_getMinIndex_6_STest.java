package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getMinIndex_6_STest {

    @Test
    public void testGetMinIndex() {
        // Create a fresh policy instance
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // By default Logback uses 1 as the minimum index
        assertEquals("Default minIndex should be 1", 1, policy.getMinIndex());

        // Change the minIndex via the public setter
        policy.setMinIndex(5);
        // The getter should now reflect the new value
        assertEquals("After setting, minIndex should be 5", 5, policy.getMinIndex());

        // Verify that changing it again works as expected
        policy.setMinIndex(2);
        assertEquals("After resetting, minIndex should be 2", 2, policy.getMinIndex());
    }
}
