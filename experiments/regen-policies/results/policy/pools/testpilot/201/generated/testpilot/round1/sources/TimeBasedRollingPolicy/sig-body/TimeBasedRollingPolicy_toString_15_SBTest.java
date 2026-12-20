package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_toString_15_SBTest {

    @Test
    public void testToString() {
        // Create a fresh instance of TimeBasedRollingPolicy.
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Compute the expected string based on the contract of toString().
        String expected = "c.q.l.core.rolling.TimeBasedRollingPolicy@" + policy.hashCode();

        // Verify that the actual toString() matches the expected format.
        assertEquals("TimeBasedRollingPolicy.toString() should return the class identifier followed by the object's hash code",
                     expected, policy.toString());
    }
}
