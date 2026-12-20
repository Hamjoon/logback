package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_getMaxHistory_10_SBDTest {

    @Test
    public void testGetMaxHistory() {
        // Create a policy instance (generic type can be Object for the test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Verify the default value (Logback's default is 0, meaning no limit)
        assertEquals("Default maxHistory should be 0", 0, policy.getMaxHistory());

        // Set a positive maxHistory and verify it is returned correctly
        policy.setMaxHistory(7);
        assertEquals("maxHistory should reflect the value set to 7", 7, policy.getMaxHistory());

        // Set maxHistory to another positive value
        policy.setMaxHistory(15);
        assertEquals("maxHistory should reflect the value set to 15", 15, policy.getMaxHistory());

        // Setting a negative value is allowed (interpreted as “no limit” in Logback)
        policy.setMaxHistory(-1);
        assertEquals("maxHistory should reflect the negative value set to -1", -1, policy.getMaxHistory());
    }
}
