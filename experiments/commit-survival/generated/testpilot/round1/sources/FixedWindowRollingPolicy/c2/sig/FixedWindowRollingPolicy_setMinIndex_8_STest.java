package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_setMinIndex_8_STest {

    @Test
    public void testSetMinIndex() {
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // first assignment
        policy.setMinIndex(3);
        assertEquals("minIndex should be set to 3", 3, policy.getMinIndex());

        // change to another valid value
        policy.setMinIndex(0);
        assertEquals("minIndex should be updated to 0", 0, policy.getMinIndex());

        // set to a larger value (still within typical range)
        policy.setMinIndex(10);
        assertEquals("minIndex should be updated to 10", 10, policy.getMinIndex());
    }
}
