package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_setMaxHistory_11_SBDTest {

    @Test
    public void testSetMaxHistory() {
        // Create a TimeBasedRollingPolicy instance (generic type is not relevant for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Verify the default value (Logback uses 0 to indicate "no limit")
        int defaultMaxHistory = policy.getMaxHistory();
        assertEquals(0, defaultMaxHistory);

        // Set a specific maxHistory value
        int expected = 7;
        policy.setMaxHistory(expected);

        // The getter should now return the value we set
        assertEquals(expected, policy.getMaxHistory());

        // Setting to another value should overwrite the previous one
        expected = 3;
        policy.setMaxHistory(expected);
        assertEquals(expected, policy.getMaxHistory());
    }
}
