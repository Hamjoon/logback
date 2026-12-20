package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_setMaxHistory_11_STest {

    @Test
    public void testSetMaxHistory() {
        // Create a policy instance (raw type is sufficient for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Verify the default value (should be 0 according to Logback's implementation)
        assertEquals("Default maxHistory should be 0", 0, policy.getMaxHistory());

        // Set a positive maxHistory and verify
        policy.setMaxHistory(7);
        assertEquals("maxHistory should be updated to 7", 7, policy.getMaxHistory());

        // Set maxHistory to zero and verify
        policy.setMaxHistory(0);
        assertEquals("maxHistory should be updated to 0", 0, policy.getMaxHistory());

        // Set a negative value (Logback does not enforce a lower bound in the setter)
        policy.setMaxHistory(-3);
        assertEquals("maxHistory should reflect the negative value set", -3, policy.getMaxHistory());
    }
}
