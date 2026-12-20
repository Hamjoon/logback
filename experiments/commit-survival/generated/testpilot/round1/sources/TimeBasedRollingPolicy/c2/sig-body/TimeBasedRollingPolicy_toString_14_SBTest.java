package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_toString_14_SBTest {

    @Test
    public void testToString() {
        // Create a concrete instance of the policy (raw type is acceptable for this test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Invoke the method under test
        String actual = policy.toString();

        // Build the expected string according to the implementation contract
        String expected = "c.q.l.core.rolling.TimeBasedRollingPolicy@" + policy.hashCode();

        // Verify that the returned string matches the expected format exactly
        assertEquals("TimeBasedRollingPolicy#toString() should return the class identifier plus hash code",
                     expected, actual);
    }
}
