package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_getMaxHistory_10_SBDTest {

    @Test
    public void testGetMaxHistory() {
        // Create a policy instance (raw type is sufficient for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Verify the default value (Logback defines the default as 0, meaning “no limit”)
        assertEquals("Default maxHistory should be 0", 0, policy.getMaxHistory());

        // Change the maxHistory and verify the getter reflects the new value
        int newMaxHistory = 7;
        policy.setMaxHistory(newMaxHistory);
        assertEquals("maxHistory should reflect the value set via setMaxHistory",
                     newMaxHistory, policy.getMaxHistory());
    }
}
