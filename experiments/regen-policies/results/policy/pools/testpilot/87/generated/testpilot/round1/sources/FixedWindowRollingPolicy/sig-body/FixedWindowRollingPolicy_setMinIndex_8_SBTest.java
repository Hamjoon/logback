package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_setMinIndex_8_SBTest {

    @Test
    public void testSetMinIndex() {
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // Verify the default value (Logback's default is 1)
        assertEquals("Default minIndex should be 1", 1, policy.getMinIndex());

        // Typical positive value
        policy.setMinIndex(5);
        assertEquals("minIndex should be updated to 5", 5, policy.getMinIndex());

        // Edge case: zero
        policy.setMinIndex(0);
        assertEquals("minIndex should be updated to 0", 0, policy.getMinIndex());

        // Edge case: negative value
        policy.setMinIndex(-3);
        assertEquals("minIndex should be updated to -3", -3, policy.getMinIndex());
    }
}
