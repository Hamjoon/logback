package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getMaxIndex_5_SBTest {

    @Test
    public void testGetMaxIndex() {
        // Verify the default maxIndex value (as defined in FixedWindowRollingPolicy)
        FixedWindowRollingPolicy defaultPolicy = new FixedWindowRollingPolicy();
        int defaultMaxIndex = defaultPolicy.getMaxIndex();
        // The default in Logback is 7; if the implementation changes, this assertion will highlight it.
        assertEquals("Default maxIndex should be 7", 7, defaultMaxIndex);

        // Set a custom maxIndex and verify that the getter returns the same value.
        FixedWindowRollingPolicy customPolicy = new FixedWindowRollingPolicy();
        int customValue = 12;
        customPolicy.setMaxIndex(customValue);
        assertEquals("Custom maxIndex should be returned by getMaxIndex()", customValue, customPolicy.getMaxIndex());
    }
}
