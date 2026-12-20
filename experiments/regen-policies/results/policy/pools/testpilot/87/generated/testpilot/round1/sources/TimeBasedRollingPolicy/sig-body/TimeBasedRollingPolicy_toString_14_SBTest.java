package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_toString_14_SBTest {

    @Test
    public void testToString() {
        // Create a fresh instance of TimeBasedRollingPolicy (raw type is sufficient for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Build the expected string according to the implementation contract
        String expected = "c.q.l.core.rolling.TimeBasedRollingPolicy@" + policy.hashCode();

        // Verify that toString() returns the expected representation
        assertEquals("TimeBasedRollingPolicy#toString() should return the class identifier plus hashCode",
                     expected, policy.toString());
    }
}
