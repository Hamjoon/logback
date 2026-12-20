package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_getMaxHistory_10_SBTest {

    @Test
    public void testGetMaxHistory() {
        // Create a policy instance (raw type is sufficient for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Verify the default value (Logback defines the default as 0, meaning “no limit”)
        assertEquals("Default maxHistory should be 0", 0, policy.getMaxHistory());

        // Change the maxHistory and verify the getter reflects the new value
        policy.setMaxHistory(7);
        assertEquals("After setting, maxHistory should be 7", 7, policy.getMaxHistory());

        // Change it again to a different value to ensure the setter works repeatedly
        policy.setMaxHistory(3);
        assertEquals("After resetting, maxHistory should be 3", 3, policy.getMaxHistory());
    }
}
