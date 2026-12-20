package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_setMaxHistory_11_SDTest {

    @Test
    public void testSetMaxHistory() {
        // Create a policy instance (generic type is not relevant for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // By default the maxHistory should be 0
        assertEquals("Default maxHistory should be 0", 0, policy.getMaxHistory());

        // Set a positive maxHistory and verify it is stored correctly
        policy.setMaxHistory(7);
        assertEquals("maxHistory should be updated to 7", 7, policy.getMaxHistory());

        // Setting it to zero should be allowed
        policy.setMaxHistory(0);
        assertEquals("maxHistory should be updated to 0", 0, policy.getMaxHistory());

        // Setting a negative value should not change the current value (remains 0)
        policy.setMaxHistory(-3);
        assertEquals("maxHistory should remain 0 after a negative value is supplied", 0, policy.getMaxHistory());
    }
}
