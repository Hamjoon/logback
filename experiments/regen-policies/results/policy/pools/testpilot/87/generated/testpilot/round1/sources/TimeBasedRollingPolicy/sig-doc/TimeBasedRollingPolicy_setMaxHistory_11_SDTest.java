package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_setMaxHistory_11_SDTest {

    @Test
    public void testSetMaxHistory() {
        // Create a TimeBasedRollingPolicy instance (raw type is sufficient for the test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Verify the default value before any configuration
        assertEquals("Default maxHistory should be 0", 0, policy.getMaxHistory());

        // Set a positive maxHistory value and verify it is stored correctly
        policy.setMaxHistory(7);
        assertEquals("maxHistory should be updated to the value set", 7, policy.getMaxHistory());

        // Set another value (including zero) to ensure the setter works repeatedly
        policy.setMaxHistory(0);
        assertEquals("maxHistory should be updated to zero", 0, policy.getMaxHistory());

        // Finally, test a negative value – Logback does not enforce a lower bound,
        // so the getter should return the exact value supplied.
        policy.setMaxHistory(-3);
        assertEquals("maxHistory should reflect the negative value set", -3, policy.getMaxHistory());
    }
}
