package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_setMaxHistory_12_SBTest {

    @Test
    public void testSetMaxHistory() {
        // Create a TimeBasedRollingPolicy instance (generic type can be Object)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Verify default maxHistory (should be 0 as per Logback's implementation)
        assertEquals(0, policy.getMaxHistory());

        // Set a positive maxHistory and verify
        policy.setMaxHistory(7);
        assertEquals(7, policy.getMaxHistory());

        // Set zero and verify
        policy.setMaxHistory(0);
        assertEquals(0, policy.getMaxHistory());

        // Set a negative value (Logback does not guard against it) and verify
        policy.setMaxHistory(-3);
        assertEquals(-3, policy.getMaxHistory());
    }
}
