package ch.qos.logback.core.util;

import ch.qos.logback.core.util.SimpleInvocationGate;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Test for {@link SimpleInvocationGate#isTooSoon(long)}.
 *
 * The gate is configured with a 1‑second increment (1000 ms). The test verifies
 * the following expectations:
 *
 * <ul>
 *   <li>Calling {@code isTooSoon(-1)} must never be considered “too soon”.</li>
 *   <li>The first call at time {@code 0} is allowed.</li>
 *   <li>A call at {@code 500 ms} (before the 1‑second window) is “too soon”.</li>
 *   <li>A call exactly at {@code 1000 ms} is allowed.</li>
 *   <li>A call at {@code 1500 ms} (still within the next window) is “too soon”.</li>
 * </ul>
 */
public class SimpleInvocationGate_isTooSoon_1_SBTest {

    @Test
    public void testIsTooSoon() {
        // Increment of 1 second (1000 ms)
        Duration increment = new Duration(1000);
        SimpleInvocationGate gate = new SimpleInvocationGate(increment);

        // Special case: -1 should never be considered "too soon"
        assertFalse("isTooSoon(-1) must return false", gate.isTooSoon(-1L));

        // First invocation at time 0: should be allowed (not too soon)
        assertFalse("First call at time 0 should not be too soon", gate.isTooSoon(0L));

        // Subsequent call before the next allowed time (500 < 1000) -> too soon
        assertTrue("Call at 500ms should be too soon", gate.isTooSoon(500L));

        // Call exactly at the next allowed time (1000) -> not too soon
        assertFalse("Call at 1000ms should not be too soon", gate.isTooSoon(1000L));

        // Call again before the following window (1500 < 2000) -> too soon
        assertTrue("Call at 1500ms should be too soon", gate.isTooSoon(1500L));
    }
}
