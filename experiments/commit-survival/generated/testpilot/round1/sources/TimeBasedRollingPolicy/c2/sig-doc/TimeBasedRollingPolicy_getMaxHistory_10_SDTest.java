package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_getMaxHistory_10_SDTest {

    @Test
    public void testGetMaxHistory() {
        // Verify the default value (no explicit configuration)
        TimeBasedRollingPolicy<Object> defaultPolicy = new TimeBasedRollingPolicy<>();
        assertEquals("Default maxHistory should be 0 (no limit)", 0, defaultPolicy.getMaxHistory());

        // Set a specific maxHistory value and verify the getter returns it
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        policy.setMaxHistory(7);
        assertEquals("maxHistory should reflect the value set via setMaxHistory(int)", 7, policy.getMaxHistory());

        // Also verify the string‑based setter works (it parses the string to int)
        TimeBasedRollingPolicy<Object> stringPolicy = new TimeBasedRollingPolicy<>();
        stringPolicy.setMaxHistory("12");
        assertEquals("maxHistory should reflect the value set via setMaxHistory(String)", 12, stringPolicy.getMaxHistory());
    }
}
