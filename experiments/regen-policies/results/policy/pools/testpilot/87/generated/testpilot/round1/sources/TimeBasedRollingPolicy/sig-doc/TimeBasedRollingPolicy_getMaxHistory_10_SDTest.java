package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_getMaxHistory_10_SDTest {

    @Test
    public void testGetMaxHistory() {
        // Create a policy instance (raw type is sufficient for the getter test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // By default Logback sets maxHistory to 0 (meaning “no limit”)
        assertEquals("Default maxHistory should be 0", 0, policy.getMaxHistory());

        // Set a positive value and verify the getter returns it
        policy.setMaxHistory(7);
        assertEquals("maxHistory should reflect the value set via setMaxHistory", 7, policy.getMaxHistory());

        // Set another positive value to ensure the getter updates correctly
        policy.setMaxHistory(15);
        assertEquals("maxHistory should be updated to the latest set value", 15, policy.getMaxHistory());

        // Although Logback does not forbid negative values, the getter should return exactly what was set.
        // This part confirms that the method does not perform hidden sanitisation.
        policy.setMaxHistory(-4);
        assertEquals("maxHistory should return the exact value that was set, even if negative", -4, policy.getMaxHistory());
    }
}
