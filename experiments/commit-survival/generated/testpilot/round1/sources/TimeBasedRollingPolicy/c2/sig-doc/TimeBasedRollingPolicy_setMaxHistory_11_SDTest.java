package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_setMaxHistory_11_SDTest {

    @Test
    public void testSetMaxHistory() {
        // Create a policy instance (raw type is acceptable for the test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Verify the default value (Logback uses 0 to mean “no limit”)
        assertEquals("Default maxHistory should be 0", 0, policy.getMaxHistory());

        // Set a positive value and verify it is stored correctly
        policy.setMaxHistory(5);
        assertEquals("maxHistory should be updated to 5", 5, policy.getMaxHistory());

        // Set zero and verify
        policy.setMaxHistory(0);
        assertEquals("maxHistory should be updated to 0", 0, policy.getMaxHistory());

        // Set a negative value – the setter does not guard against it,
        // so the internal field should reflect the value that was passed.
        policy.setMaxHistory(-1);
        assertEquals("maxHistory should reflect the negative value set", -1, policy.getMaxHistory());
    }
}
