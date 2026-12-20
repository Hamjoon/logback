package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultInvocationGate_isTooSoon_1_SBTest {

    @Test
    public void testIsTooSoon() {
        // time window = 1 second, maxInvocations = 2 (the exact value is not critical for this test)
        // The DefaultInvocationGate constructor expects three long arguments:
        //   timeWindow, maxInvocations, and an initial mask value.
        // We use a mask of 0L for the initial state.
        DefaultInvocationGate gate = new DefaultInvocationGate(1000L, 2L, 0L);

        long baseTime = System.currentTimeMillis();

        // 1st invocation: mask is 0, maskMatch == true → returns false (not too soon)
        assertFalse("First call should not be too soon", gate.isTooSoon(baseTime));

        // 2nd invocation with the same timestamp:
        // mask is still 0, maskMatch == true → returns false,
        // but because currentTime < lowerLimitForMaskMatch, mask is increased to 1
        assertFalse("Second call (same time) should not be too soon", gate.isTooSoon(baseTime));

        // 3rd invocation with the same timestamp:
        // mask is now 1, maskMatch == false → still within the window → returns true (too soon)
        assertTrue("Third call (same time) should be too soon", gate.isTooSoon(baseTime));

        // Advance time beyond the configured window (2 seconds later)
        long laterTime = baseTime + 2000L;

        // Because currentTime > upperLimitForNoMaskMatch, mask is decreased and limits are refreshed.
        // The method should now return false (not too soon) even though maskMatch is false.
        assertFalse("Call after window expiry should not be too soon", gate.isTooSoon(laterTime));

        // A subsequent call immediately after the previous one (still within the new window)
        // should be considered too soon again because maskMatch will be false and we are
        // still before the updated upper limit.
        assertTrue("Subsequent call within the refreshed window should be too soon", gate.isTooSoon(laterTime));
    }
}
