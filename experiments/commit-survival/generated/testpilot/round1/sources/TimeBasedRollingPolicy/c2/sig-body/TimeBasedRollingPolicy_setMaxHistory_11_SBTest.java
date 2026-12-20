package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_setMaxHistory_11_SBTest {

    @Test
    public void testSetMaxHistory() {
        // Create a TimeBasedRollingPolicy instance (type parameter is irrelevant for this test)
        TimeBasedRollingPolicy<String> policy = new TimeBasedRollingPolicy<>();

        // Verify the default maxHistory (should be 0 as per Logback's implementation)
        assertEquals("Default maxHistory should be 0", 0, policy.getMaxHistory());

        // Set a positive maxHistory value and verify it is stored correctly
        policy.setMaxHistory(7);
        assertEquals("maxHistory should be updated to 7", 7, policy.getMaxHistory());

        // Set another value (including zero) to ensure the setter works for any int
        policy.setMaxHistory(0);
        assertEquals("maxHistory should be updated to 0", 0, policy.getMaxHistory());

        // Finally, set a negative value – Logback does not guard against negatives in the setter,
        // so the internal field should reflect the exact value passed.
        policy.setMaxHistory(-3);
        assertEquals("maxHistory should reflect the negative value -3", -3, policy.getMaxHistory());
    }
}
