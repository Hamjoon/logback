package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getMinIndex_6_STest {

    @Test
    public void testGetMinIndex() {
        // Create a new instance of the policy
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // By default Logback sets the minimum index to 1
        assertEquals("Default minIndex should be 1", 1, policy.getMinIndex());

        // Change the minIndex to a custom value and verify the getter reflects it
        int customMin = 5;
        policy.setMinIndex(customMin);
        assertEquals("After setting, minIndex should match the custom value", customMin, policy.getMinIndex());

        // Verify that setting another value works as expected
        customMin = 0; // Logback allows 0 as a valid index (used for “no index” in some configs)
        policy.setMinIndex(customMin);
        assertEquals("minIndex should be updated to the new value", customMin, policy.getMinIndex());
    }
}
