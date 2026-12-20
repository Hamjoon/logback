package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_getMaxHistory_10_STest {

    @Test
    public void testGetMaxHistory() {
        // Create a fresh instance of the policy
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // By default the maxHistory should be 0 (no limit)
        assertEquals("Default maxHistory should be 0", 0, policy.getMaxHistory());

        // Set a specific maxHistory value and verify the getter returns it
        int expected = 7;
        policy.setMaxHistory(expected);
        assertEquals("maxHistory should reflect the value set via setMaxHistory()", expected, policy.getMaxHistory());

        // Changing the value again should be reflected as well
        expected = 15;
        policy.setMaxHistory(expected);
        assertEquals("maxHistory should be updated after a second setMaxHistory() call", expected, policy.getMaxHistory());
    }
}
