package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_getMaxHistory_10_SDTest {

    @Test
    public void testGetMaxHistory() {
        // Create a policy instance (raw type is sufficient for this test)
        TimeBasedRollingPolicy policy = new TimeBasedRollingPolicy();

        // By default the maxHistory should be 0 (no limit)
        assertEquals("Default maxHistory should be 0", 0, policy.getMaxHistory());

        // Set maxHistory using the int setter and verify
        policy.setMaxHistory(5);
        assertEquals("maxHistory should reflect the value set via int setter", 5, policy.getMaxHistory());

        // Set maxHistory using the String setter and verify
        policy.setMaxHistory("10");
        assertEquals("maxHistory should reflect the value set via String setter", 10, policy.getMaxHistory());
    }
}
