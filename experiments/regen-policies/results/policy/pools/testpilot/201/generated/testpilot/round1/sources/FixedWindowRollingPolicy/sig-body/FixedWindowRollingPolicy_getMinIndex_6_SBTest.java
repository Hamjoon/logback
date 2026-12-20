package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getMinIndex_6_SBTest {

    @Test
    public void testGetMinIndex() {
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // Verify the default value (Logback defines the default as 1)
        int defaultMin = policy.getMinIndex();
        assertTrue("Default minIndex should be >= 1", defaultMin >= 1);

        // Change the minIndex and verify the getter reflects the change
        policy.setMinIndex(5);
        assertEquals("Getter should return the value set via setter", 5, policy.getMinIndex());

        // Change it again to a different valid value
        policy.setMinIndex(10);
        assertEquals("Getter should return the newly set value", 10, policy.getMinIndex());
    }
}
