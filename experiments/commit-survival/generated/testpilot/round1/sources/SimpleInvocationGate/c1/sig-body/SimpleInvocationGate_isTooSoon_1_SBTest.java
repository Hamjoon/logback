package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SimpleInvocationGate_isTooSoon_1_SBTest {

    @Test
    public void testIsTooSoon() {
        // Increment of 1000 ms
        SimpleInvocationGate gate = new SimpleInvocationGate(new Duration(1000));

        // 1. Special case: -1 should never be considered “too soon”.
        assertFalse("isTooSoon(-1) must return false", gate.isTooSoon(-1L));

        // 2. First invocation at time 0 – should be allowed (returns false)
        assertFalse("First call at time 0 must not be too soon", gate.isTooSoon(0L));

        // 3. Second invocation at the same time – now we are within the 1000 ms window
        assertTrue("Second call at time 0 must be too soon", gate.isTooSoon(0L));

        // 4. Invocation exactly at the next allowed time (1000 ms) – allowed again
        assertFalse("Call at time 1000 must not be too soon", gate.isTooSoon(1000L));

        // 5. Invocation before the following window expires (e.g., 1500 ms) – still too soon
        assertTrue("Call at time 1500 must be too soon", gate.isTooSoon(1500L));
    }
}
