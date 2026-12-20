package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class SizeAndTimeBasedRollingPolicy_toString_3_SBTest {

    @Test
    public void testToString() {
        // Create an instance of the policy (type parameter can be any Object)
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();

        // Build the expected string according to the implementation of toString()
        String expected = "c.q.l.core.rolling.SizeAndTimeBasedRollingPolicy@" + policy.hashCode();

        // Verify that toString() returns the expected representation
        assertEquals(expected, policy.toString());
    }
}
