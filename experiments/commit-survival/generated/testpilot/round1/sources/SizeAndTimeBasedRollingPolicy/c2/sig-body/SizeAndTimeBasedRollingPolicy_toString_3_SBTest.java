package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class SizeAndTimeBasedRollingPolicy_toString_3_SBTest {

    @Test
    public void testToString() {
        // Create a fresh instance of the rolling policy.
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();

        // Build the expected string according to the implementation contract.
        String expected = "c.q.l.core.rolling.SizeAndTimeBasedRollingPolicy@" + policy.hashCode();

        // Verify that toString() returns exactly the expected representation.
        assertEquals(expected, policy.toString());
    }
}
