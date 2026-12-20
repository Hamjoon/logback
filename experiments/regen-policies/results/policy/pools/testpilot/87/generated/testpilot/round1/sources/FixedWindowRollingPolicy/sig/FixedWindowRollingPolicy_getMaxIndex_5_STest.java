package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getMaxIndex_5_STest {

    @Test
    public void testGetMaxIndex() {
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // Verify the default maxIndex (Logback's default is 7)
        assertEquals("Default maxIndex should be 7", 7, policy.getMaxIndex());

        // Change the maxIndex and verify the getter reflects the new value
        policy.setMaxIndex(3);
        assertEquals("maxIndex after setMaxIndex(3) should be 3", 3, policy.getMaxIndex());

        // Set another value to ensure the getter continues to work
        policy.setMaxIndex(10);
        assertEquals("maxIndex after setMaxIndex(10) should be 10", 10, policy.getMaxIndex());
    }
}
