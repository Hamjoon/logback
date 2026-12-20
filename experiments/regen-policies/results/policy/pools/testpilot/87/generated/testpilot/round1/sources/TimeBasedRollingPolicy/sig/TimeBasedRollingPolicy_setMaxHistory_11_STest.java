package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_setMaxHistory_11_STest {

    @Test
    public void testSetMaxHistory() {
        // Create a TimeBasedRollingPolicy instance (raw type is sufficient for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // By default the maxHistory should be 0 (no history limit)
        assertEquals("Default maxHistory should be 0", 0, policy.getMaxHistory());

        // Set a positive maxHistory value
        int expected = 7;
        policy.setMaxHistory(expected);

        // Verify that the internal field was updated accordingly
        assertEquals("maxHistory should be updated to the value set via setMaxHistory",
                     expected, policy.getMaxHistory());

        // Set another value to ensure the setter works repeatedly
        expected = 15;
        policy.setMaxHistory(expected);
        assertEquals("maxHistory should reflect the most recent set value",
                     expected, policy.getMaxHistory());
    }
}
