package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_getMaxHistory_10_SBTest {

    @Test
    public void testGetMaxHistory() {
        // Create a TimeBasedRollingPolicy instance (generic type is irrelevant for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Verify the default value (Logback uses 0 to indicate “no limit”)
        int defaultMaxHistory = policy.getMaxHistory();
        assertEquals("Default maxHistory should be 0 (no limit)", 0, defaultMaxHistory);

        // Set a specific maxHistory value
        int expected = 7;
        policy.setMaxHistory(expected);

        // The getter should now return the value we set
        int actual = policy.getMaxHistory();
        assertEquals("getMaxHistory should return the value set via setMaxHistory", expected, actual);
    }
}
