package ch.qos.logback.core.util;

import ch.qos.logback.core.util.SimpleInvocationGate;
import java.time.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SimpleInvocationGate_isTooSoon_1_STest {

    @Test
    public void testIsTooSoon() {
        // interval of 1 second (1000 ms)
        long interval = 1000L;
        SimpleInvocationGate gate = new SimpleInvocationGate(Duration.ofMillis(interval));

        long baseTime = 10_000L; // arbitrary start time in ms

        // First invocation: should NOT be too soon (gate opens)
        assertFalse("First call should not be too soon", gate.isTooSoon(baseTime));

        // Second invocation within the interval: should be too soon
        assertTrue("Call within interval should be too soon", gate.isTooSoon(baseTime + 500L));

        // A call still within the same interval (same timestamp) must remain too soon
        assertTrue("Repeated call with same timestamp should stay too soon", gate.isTooSoon(baseTime + 500L));

        // After the interval has elapsed: should NOT be too soon (gate opens again)
        assertFalse("Call after interval should not be too soon", gate.isTooSoon(baseTime + 1500L));

        // And a subsequent call right after that (still within new interval) should be too soon again
        assertTrue("Subsequent call within new interval should be too soon", gate.isTooSoon(baseTime + 1600L));
    }
}
