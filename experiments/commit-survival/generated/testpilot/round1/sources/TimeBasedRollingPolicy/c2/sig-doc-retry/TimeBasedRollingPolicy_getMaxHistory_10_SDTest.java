package ch.qos.logback.core.rolling;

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

        // The API only provides an int‑based setter, so we verify that calling it with a parsed
        // integer from a string works as expected.
        TimeBasedRollingPolicy<Object> stringPolicy = new TimeBasedRollingPolicy<>();
        stringPolicy.setMaxHistory(Integer.parseInt("12"));
        assertEquals("maxHistory should reflect the value set via setMaxHistory(int) after parsing a string", 12, stringPolicy.getMaxHistory());
    }
}
