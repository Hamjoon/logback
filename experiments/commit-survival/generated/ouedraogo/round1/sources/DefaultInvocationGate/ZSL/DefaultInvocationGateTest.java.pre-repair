package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultInvocationGateTest {

    /**
     * Verify the default construction values.
     */
    @Test
    public void testInitialState() {
        long now = System.currentTimeMillis();
        DefaultInvocationGate gate = new DefaultInvocationGate(now, now, now);
        // default mask is DEFAULT_MASK (0xF)
        assertEquals(DefaultInvocationGate.DEFAULT_MASK, gate.getMask());
        // no invocations yet
        assertEquals(0L, gate.getInvocationCounter());
    }

    /**
     * When a mask match occurs and the supplied time is *earlier* than the
     * lower limit, the mask must be increased.
     * The method should return {@code false} because a mask match happened.
     */
    @Test
    public void testIncreaseMaskWhenTooSoon() {
        long initTime = 1000L;
        // use the default thresholds (100 / 800)
        DefaultInvocationGate gate = new DefaultInvocationGate(initTime, initTime, initTime);

        // Call isTooSoon enough times to hit a mask match.
        // With the default mask (0xF) the 16th call (counter 15) triggers a match.
        boolean result = false;
        for (int i = 0; i < 16; i++) {
            result = gate.isTooSoon(initTime); // same time -> always < lowerLimit
        }

        // The 16th call should have been a mask match → result must be false
        assertFalse("Mask match should cause isTooSoon to return false", result);

        // Mask must have been increased: (0xF << 1) | 1 = 0x1F
        assertEquals(0x1FL, gate.getMask());

        // Counter must have been incremented 16 times
        assertEquals(16L, gate.getInvocationCounter());
    }

    /**
     * When there is no mask match and the supplied time is *later* than the
     * upper limit, the mask must be decreased.
     * The method should return {@code false} because the early‑return path is taken.
     */
    @Test
    public void testDecreaseMaskWhenTooLate() {
        long initTime = 2000L;
        // default thresholds: min = 100, max = 800
        DefaultInvocationGate gate = new DefaultInvocationGate(initTime, initTime, initTime);

        // Provide a time that is beyond the upper limit (init + 800)
        long tooLate = initTime + DefaultInvocationGate.MASK_DECREASE_THRESHOLD + 1; // > upper limit

        // First call: counter = 0, maskMatch = false, time > upperLimit → decreaseMask
        boolean result = gate.isTooSoon(tooLate);

        // The method returns false because of the early return after decreasing mask
        assertFalse("When too late without a mask match, isTooSoon should return false", result);

        // Default mask 0xF >>> 2 = 0x3
        assertEquals(0x3L, gate.getMask());

        // Counter should have been incremented once
        assertEquals(1L, gate.getInvocationCounter());
    }

    /**
     * The mask must never grow beyond {@code MAX_MASK}. After reaching the maximum,
     * further attempts to increase it must leave the mask unchanged.
     */
    @Test
    public void testMaskDoesNotExceedMaximum() {
        long initTime = 3000L;
        DefaultInvocationGate gate = new DefaultInvocationGate(initTime, initTime, initTime);

        // Helper: repeatedly cause a mask match with a time that is always "too soon"
        // so that increaseMask is invoked on every match.
        // We will loop until the mask reaches MAX_MASK.
        long currentTime = initTime;
        while (gate.getMask() < DefaultInvocationGate.MAX_MASK) {
            // Perform enough calls to hit a mask match for the current mask.
            // For a mask of value M, a match occurs when (counter & M) == M.
            // The distance between matches is (M + 1). We'll simply call enough
            // times to guarantee a match.
            long targetCalls = gate.getMask() + 1; // safe upper bound
            for (long i = 0; i < targetCalls; i++) {
                gate.isTooSoon(currentTime);
            }
        }

        // At this point mask should be exactly MAX_MASK
        assertEquals(DefaultInvocationGate.MAX_MASK, gate.getMask());

        // Record the mask value before attempting another increase
        long maskBefore = gate.getMask();

        // Perform another mask‑match operation (time still "too soon")
        // One extra call is enough because the counter will eventually hit a match.
        for (int i = 0; i < 100; i++) {
            gate.isTooSoon(currentTime);
        }

        // The mask must stay at MAX_MASK
        assertEquals("Mask must not exceed MAX_MASK", maskBefore, gate.getMask());
    }

    /**
     * Verify that the invocation counter reflects the total number of calls
     * to {@link DefaultInvocationGate#isTooSoon(long)} regardless of mask matches.
     */
    @Test
    public void testInvocationCounterIncrements() {
        long initTime = 4000L;
        DefaultInvocationGate gate = new DefaultInvocationGate(initTime, initTime, initTime);

        int calls = 42;
        for (int i = 0; i < calls; i++) {
            gate.isTooSoon(initTime); // time does not matter for the counter
        }

        assertEquals(calls, gate.getInvocationCounter());
    }
}
