package ch.qos.logback.core.util;

import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.Test;

import java.time.Duration;

import static org.junit.Assert.*;

public class SimpleInvocationGate_isTooSoon_1_STest {

    @Test
    public void testIsTooSoon() {
        // interval of 1 second (1000 ms)
        long interval = 1000L;
        SimpleInvocationGate gate = new SimpleInvocationGate(Duration.ofMillis(interval));

        // first invocation – no previous call, should NOT be too soon
        long t0 = 10_000L;
        assertFalse("First call should not be too soon", gate.isTooSoon(t0));

        // second invocation within the interval – should be too soon
        long t1 = t0 + 500L; // 0.5 seconds later
        assertTrue("Call 0.5s later should be too soon", gate.isTooSoon(t1));

        // third invocation after the interval – should NOT be too soon
        long t2 = t0 + 1_500L; // 1.5 seconds later
        assertFalse("Call 1.5s later should not be too soon", gate.isTooSoon(t2));

        // fourth invocation shortly after the successful call – should be too soon again
        long t3 = t2 + 200L; // 0.2 seconds later
        assertTrue("Call 0.2s after a successful call should be too soon", gate.isTooSoon(t3));
    }
}
