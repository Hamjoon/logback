package ch.qos.logback.core.util;

import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.Test;
import java.time.Duration;
import static org.junit.Assert.*;

public class SimpleInvocationGate_isTooSoon_1_STest {

    @Test
    public void testIsTooSoon() {
        // interval of 1000 milliseconds
        long interval = 1000L;
        SimpleInvocationGate gate = new SimpleInvocationGate(Duration.ofMillis(interval));

        long baseTime = 10_000L; // arbitrary start time

        // First invocation: should NOT be too soon (returns false)
        assertFalse("First call should not be too soon", gate.isTooSoon(baseTime));

        // Second invocation within the interval: should be too soon (returns true)
        assertTrue("Call within interval should be too soon", gate.isTooSoon(baseTime + 500L));

        // Third invocation after the interval has passed: should NOT be too soon (returns false)
        assertFalse("Call after interval should not be too soon", gate.isTooSoon(baseTime + 1_500L));

        // After the successful third call, the gate's internal timestamp is updated.
        // A subsequent call that is still within the new interval should be too soon.
        assertTrue("Subsequent call within new interval should be too soon", gate.isTooSoon(baseTime + 2_000L));
    }
}
