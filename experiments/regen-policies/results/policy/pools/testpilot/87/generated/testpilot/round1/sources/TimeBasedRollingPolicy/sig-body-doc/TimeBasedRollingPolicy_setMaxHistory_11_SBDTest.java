package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_setMaxHistory_11_SBDTest {

    @Test
    public void testSetMaxHistory() {
        // Create a TimeBasedRollingPolicy instance (generic type is irrelevant for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Verify that the default maxHistory is the expected default (usually 0)
        assertEquals(0, policy.getMaxHistory());

        // Set a positive maxHistory value and verify it is stored correctly
        int positiveValue = 7;
        policy.setMaxHistory(positiveValue);
        assertEquals(positiveValue, policy.getMaxHistory());

        // Set zero and verify
        policy.setMaxHistory(0);
        assertEquals(0, policy.getMaxHistory());

        // Set a negative value (Logback allows it, meaning "no limit") and verify
        int negativeValue = -1;
        policy.setMaxHistory(negativeValue);
        assertEquals(negativeValue, policy.getMaxHistory());
    }
}
