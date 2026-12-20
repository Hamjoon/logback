package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getMinIndex_6_STest {

    @Test
    public void testGetMinIndex() {
        // Create a new policy instance – it should have the default minIndex (1)
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        assertEquals("Default minIndex should be 1", 1, policy.getMinIndex());

        // Change the minIndex via the public setter and verify the getter reflects the change
        policy.setMinIndex(5);
        assertEquals("After setting, minIndex should be 5", 5, policy.getMinIndex());

        // Setting to zero is allowed (logback treats 0 as a valid index); verify the getter
        policy.setMinIndex(0);
        assertEquals("After setting to 0, minIndex should be 0", 0, policy.getMinIndex());
    }
}
