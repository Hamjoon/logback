package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_getMaxHistory_10_SBTest {

    @Test
    public void testGetMaxHistory() {
        // Create a policy instance (raw type is sufficient for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // By default the maxHistory should be 0 (no limit)
        assertEquals("Default maxHistory should be 0", 0, policy.getMaxHistory());

        // Set a specific maxHistory value and verify the getter returns it
        policy.setMaxHistory(7);
        assertEquals("maxHistory should reflect the value set via setMaxHistory", 7, policy.getMaxHistory());

        // Change the value again to ensure the getter updates correctly
        policy.setMaxHistory(3);
        assertEquals("maxHistory should reflect the new value after being changed", 3, policy.getMaxHistory());
    }
}
