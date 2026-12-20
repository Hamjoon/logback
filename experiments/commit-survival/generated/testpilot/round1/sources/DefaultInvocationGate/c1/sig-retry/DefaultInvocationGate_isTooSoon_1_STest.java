package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultInvocationGate_isTooSoon_1_STest {

    @Test
    public void testIsTooSoon() {
        // Create a gate with a 1000 ms invocation delay.
        // The other two parameters (maxInvocations, maxTime) are set to 0
        // because this test only cares about the delay behaviour.
        DefaultInvocationGate gate = new DefaultInvocationGate(1000L, 0L, 0L);

        // First invocation at time 1000 ms – should NOT be too soon
        long t1 = 1000L;
        assertFalse("First call should not be too soon", gate.isTooSoon(t1));

        // Second invocation 500 ms later – should be too soon
        long t2 = t1 + 500L;
        assertTrue("Call 500 ms after previous should be too soon", gate.isTooSoon(t2));

        // Third invocation exactly 1000 ms after the first successful call – should NOT be too soon
        long t3 = t1 + 1000L;
        assertFalse("Call 1000 ms after first successful call should not be too soon", gate.isTooSoon(t3));

        // Fourth invocation 200 ms after the third successful call – should be too soon again
        long t4 = t3 + 200L;
        assertTrue("Call 200 ms after last successful call should be too soon", gate.isTooSoon(t4));
    }
}
