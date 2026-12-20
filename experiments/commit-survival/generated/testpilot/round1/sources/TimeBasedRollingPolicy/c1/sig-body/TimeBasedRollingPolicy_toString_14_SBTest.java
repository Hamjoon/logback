package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_toString_14_SBTest {

    @Test
    public void testToString() {
        // Create a fresh instance of the policy. No configuration is required for the toString() test.
        TimeBasedRollingPolicy policy = new TimeBasedRollingPolicy();

        // Invoke the method under test.
        String actual = policy.toString();

        // Build the expected representation using the same hashCode value.
        String expected = "c.q.l.core.rolling.TimeBasedRollingPolicy@" + policy.hashCode();

        // Verify that the actual string matches the expected format exactly.
        assertEquals("TimeBasedRollingPolicy#toString() should return the class identifier followed by the object's hash code",
                     expected, actual);
    }
}
