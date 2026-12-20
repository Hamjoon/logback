package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_setMaxHistory_12_SDTest {

    @Test
    public void testSetMaxHistory() {
        // Create a TimeBasedRollingPolicy instance for a generic type (String is fine)
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();

        // Verify the default value (should be 0 according to Logback's implementation)
        assertEquals("Default maxHistory should be 0", 0, policy.getMaxHistory());

        // Set a positive maxHistory value and verify it is stored correctly
        policy.setMaxHistory(7);
        assertEquals("maxHistory should be updated to the value set", 7, policy.getMaxHistory());

        // Set another value to ensure the setter can be called multiple times
        policy.setMaxHistory(3);
        assertEquals("maxHistory should reflect the most recent set value", 3, policy.getMaxHistory());

        // Edge case: setting a negative value – Logback stores the negative value as‑is
        policy.setMaxHistory(-5);
        assertEquals("Negative maxHistory should be stored as‑is", -5, policy.getMaxHistory());
    }
}
