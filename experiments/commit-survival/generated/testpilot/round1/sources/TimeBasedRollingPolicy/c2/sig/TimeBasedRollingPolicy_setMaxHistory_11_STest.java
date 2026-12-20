package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_setMaxHistory_11_STest {

    @Test
    public void testSetMaxHistory() {
        // Create a TimeBasedRollingPolicy instance (type parameter is irrelevant for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Verify the default maxHistory value (should be 0 as per Logback's implementation)
        assertEquals("Default maxHistory should be 0", 0, policy.getMaxHistory());

        // Set a positive maxHistory and verify it is stored correctly
        policy.setMaxHistory(7);
        assertEquals("maxHistory should be updated to 7", 7, policy.getMaxHistory());

        // Set another value to ensure the setter overwrites the previous one
        policy.setMaxHistory(3);
        assertEquals("maxHistory should be updated to 3", 3, policy.getMaxHistory());

        // Setting a negative value is allowed by the setter (no validation in Logback);
        // the getter should reflect the same value.
        policy.setMaxHistory(-5);
        assertEquals("maxHistory should reflect the negative value set", -5, policy.getMaxHistory());
    }
}
