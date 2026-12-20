package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_getMaxHistory_10_STest {

    @Test
    public void testGetMaxHistory() {
        // Create a fresh instance – no context or file configuration is required for the getter.
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // 1. Verify the default value (as defined in the source) is 0.
        assertEquals("Default maxHistory should be 0", 0, policy.getMaxHistory());

        // 2. Set a positive maxHistory and verify the getter returns the same value.
        policy.setMaxHistory(5);
        assertEquals("maxHistory should reflect the value set via setMaxHistory", 5, policy.getMaxHistory());

        // 3. Set a different positive value to ensure the getter updates correctly.
        policy.setMaxHistory(12);
        assertEquals("maxHistory should be updated to the new value", 12, policy.getMaxHistory());

        // 4. Set a negative value – the policy does not guard against it, so the getter should return it unchanged.
        policy.setMaxHistory(-3);
        assertEquals("maxHistory should return the negative value that was set", -3, policy.getMaxHistory());
    }
}
