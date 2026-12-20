package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_getMaxHistory_10_SBDTest {

    @Test
    public void testGetMaxHistory() {
        // Verify default value (no explicit configuration)
        TimeBasedRollingPolicy<Object> defaultPolicy = new TimeBasedRollingPolicy<>();
        assertEquals("Default maxHistory should be 0 (no limit)", 0, defaultPolicy.getMaxHistory());

        // Set a specific maxHistory and verify the getter returns the same value
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        policy.setMaxHistory(7);
        assertEquals("Getter should return the value set via setMaxHistory", 7, policy.getMaxHistory());

        // Change the value again to ensure the setter updates the internal state
        policy.setMaxHistory(3);
        assertEquals("Getter should reflect the most recent setMaxHistory call", 3, policy.getMaxHistory());
    }
}
