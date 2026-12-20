package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_setMaxHistory_11_SBTest {

    @Test
    public void testSetMaxHistory() {
        // Create a TimeBasedRollingPolicy instance (raw type to avoid generic complications)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Verify the default maxHistory (Logback defaults to 0 meaning "no limit")
        int defaultMaxHistory = policy.getMaxHistory();
        assertEquals("Default maxHistory should be 0", 0, defaultMaxHistory);

        // Set a positive maxHistory value and verify it is stored correctly
        policy.setMaxHistory(7);
        assertEquals("maxHistory should be set to 7", 7, policy.getMaxHistory());

        // Set maxHistory to zero (edge case) and verify
        policy.setMaxHistory(0);
        assertEquals("maxHistory should be set to 0", 0, policy.getMaxHistory());

        // Set maxHistory to a larger value and verify
        policy.setMaxHistory(123);
        assertEquals("maxHistory should be set to 123", 123, policy.getMaxHistory());
    }
}
