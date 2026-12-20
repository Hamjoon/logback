package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_getCheckIncrement_5_SBTest {

    @Test
    public void testGetCheckIncrement() {
        // Create a SizeBasedTriggeringPolicy instance
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // Prepare a Duration instance (10 milliseconds – the constructor takes a long value)
        Duration expected = new Duration(10L);

        // Set the check increment on the policy
        policy.setCheckIncrement(expected);

        // Retrieve the check increment via the getter
        Duration actual = policy.getCheckIncrement();

        // Verify that the returned Duration is the same instance we set
        assertSame("The returned Duration should be the same instance that was set", expected, actual);

        // Additionally verify that the value inside the Duration is correct
        assertEquals("The milliseconds value of the Duration should be 10", 10L, actual.getMilliseconds());
    }
}
