package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_getMaxIndex_5_STest {

    @Test
    public void testGetMaxIndex() {
        // Create a new instance of the policy
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // Verify the default max index is a non‑negative value (Logback defaults to 7)
        int defaultMax = policy.getMaxIndex();
        assertTrue("Default max index should be non‑negative", defaultMax >= 0);

        // Change the max index using the public setter and verify the getter reflects the change
        int newMax = 12;
        policy.setMaxIndex(newMax);
        assertEquals("Getter should return the value set via setter", newMax, policy.getMaxIndex());

        // Test another value to ensure consistency
        newMax = 3;
        policy.setMaxIndex(newMax);
        assertEquals("Getter should update after subsequent set", newMax, policy.getMaxIndex());
    }
}
