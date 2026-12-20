package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_getMaxHistory_11_SDTest {

    @Test
    public void testGetMaxHistory() {
        // Create a TimeBasedRollingPolicy instance (raw type is sufficient for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Define the expected max history value
        int expectedMaxHistory = 7;

        // Set the maxHistory on the policy
        policy.setMaxHistory(expectedMaxHistory);

        // Retrieve the value via getMaxHistory and verify it matches the expected value
        int actualMaxHistory = policy.getMaxHistory();

        assertEquals("The maxHistory returned by getMaxHistory() should match the value set via setMaxHistory()", 
                     expectedMaxHistory, actualMaxHistory);
    }
}
