package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_getMaxHistory_11_STest {

    @Test
    public void testGetMaxHistory() {
        // Create a fresh instance – no context or file configuration required for this getter.
        TimeBasedRollingPolicy<?> policy = new TimeBasedRollingPolicy<>();

        // By default the maxHistory should be 0 (no limit).
        assertEquals("Default maxHistory should be 0", 0, policy.getMaxHistory());

        // Set a specific maxHistory value and verify the getter returns it.
        int expected = 7;
        policy.setMaxHistory(expected);
        assertEquals("maxHistory should reflect the value set via setMaxHistory()", expected, policy.getMaxHistory());
    }
}
