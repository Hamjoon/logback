package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultInvocationGate_isTooSoon_1_STest {

    @Test
    public void testIsTooSoon() {
        // interval of 1000 milliseconds; the other two parameters are set to very high values
        // because this test only cares about the interval behaviour.
        DefaultInvocationGate gate = new DefaultInvocationGate(1000L, Long.MAX_VALUE, Long.MAX_VALUE);

        long t0 = 0L;
        // First invocation should not be considered "too soon"
        assertFalse("First call should return false", gate.isTooSoon(t0));

        // A call within the interval should be "too soon"
        long tWithin = t0 + 500L;
        assertTrue("Call 500ms later should be too soon", gate.isTooSoon(tWithin));

        // A call exactly at the interval boundary should not be "too soon"
        long tExact = t0 + 1000L;
        assertFalse("Call 1000ms later should not be too soon", gate.isTooSoon(tExact));

        // After the successful (non‑too‑soon) call, the gate's lastInvocation is updated.
        // Another call within the new interval should be "too soon" again.
        long tAfterExact = tExact + 200L;
        assertTrue("Call 200ms after the last successful call should be too soon", gate.isTooSoon(tAfterExact));

        // Finally, a call beyond the interval from the last successful invocation should be allowed.
        long tBeyond = tExact + 1200L; // 1200ms after the last successful call at tExact
        assertFalse("Call 1200ms after the last successful call should not be too soon", gate.isTooSoon(tBeyond));
    }
}
