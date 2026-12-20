package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getMaxIndex_5_STest {

    @Test
    public void testGetMaxIndex() {
        // Create a new instance – no start() required for getMaxIndex()
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // 1. Verify the default max index (Logback's default is 7)
        assertEquals("Default maxIndex should be 7", 7, policy.getMaxIndex());

        // 2. Change the max index and verify the getter reflects the new value
        policy.setMaxIndex(3);
        assertEquals("After setMaxIndex(3) the getter should return 3", 3, policy.getMaxIndex());

        // 3. Set another value to ensure the getter continues to work
        policy.setMaxIndex(10);
        assertEquals("After setMaxIndex(10) the getter should return 10", 10, policy.getMaxIndex());
    }
}
