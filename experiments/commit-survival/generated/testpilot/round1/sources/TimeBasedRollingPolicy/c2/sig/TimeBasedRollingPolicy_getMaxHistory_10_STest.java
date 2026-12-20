package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_getMaxHistory_10_STest {

    @Test
    public void testGetMaxHistory() {
        // Create a TimeBasedRollingPolicy instance (raw type is sufficient for the test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // By default, maxHistory should be 0 (no history limit)
        assertEquals("Default maxHistory should be 0", 0, policy.getMaxHistory());

        // Set a specific maxHistory value and verify the getter returns it
        int expected = 7;
        policy.setMaxHistory(expected);
        assertEquals("maxHistory should reflect the value set via setMaxHistory", expected, policy.getMaxHistory());

        // Change the value again to ensure the setter updates the internal state
        expected = 15;
        policy.setMaxHistory(expected);
        assertEquals("maxHistory should be updated after a second setMaxHistory call", expected, policy.getMaxHistory());
    }
}
