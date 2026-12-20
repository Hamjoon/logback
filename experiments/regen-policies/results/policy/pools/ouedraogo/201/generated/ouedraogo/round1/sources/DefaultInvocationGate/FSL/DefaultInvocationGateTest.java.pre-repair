package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultInvocationGateTest {

    /**
     * Verify the default construction sets the expected initial values.
     */
    @Test
    public void testInitialState() {
        long now = 12345L;
        DefaultInvocationGate gate = new DefaultInvocationGate();

        // default mask
        assertEquals(DefaultInvocationGate.DEFAULT_MASK, gate.getMask());

        // invocation counter starts at 0
        assertEquals(0L, gate.getInvocationCounter());

        // lower/upper limits are based on the supplied current time (now)
        // Since we cannot read the private fields directly, we use the fact that
        // they are package‑private and therefore accessible from the test class.
        assertEquals(now + gate.minDelayThreshold, gate.lowerLimitForMaskMatch);
        assertEquals(now + gate.maxDelayThreshold, gate.upperLimitForNoMaskMatch);
    }

    /**
     * When a mask match occurs and the supplied time is earlier than the lower
     * limit, the mask must be increased.
     */
    @Test
    public void testMaskIncreaseWhenTooSoon() {
        long baseTime = 0L;
        long minDelay = 100L;
        long maxDelay = 800L;
        DefaultInvocationGate gate = new DefaultInvocationGate(minDelay, maxDelay, baseTime);

        // first 15 calls: maskMatch == false, no change to mask
        for (int i = 0; i < 15; i++) {
            assertTrue(gate.isTooSoon(50L)); // within limits, should return true
        }
        assertEquals(15L, gate.getInvocationCounter());

        // 16th call: maskMatch == true (counter == 15)
        // currentTime (50) is less than lowerLimit (100) → mask should increase
        boolean result = gate.isTooSoon(50L);
        assertFalse("isTooSoon must return false when maskMatch is true", result);

        // mask increased: (0xF << 1) | 1 == 0x1F
        assertEquals(0x1F, gate.getMask());

        // limits must have been refreshed to currentTime + thresholds
        assertEquals(50L + minDelay, gate.lowerLimitForMaskMatch);
        assertEquals(50L + maxDelay, gate.upperLimitForNoMaskMatch);
    }

    /**
     * When a mask match does *not* occur and the supplied time is later than the
     * upper limit, the mask must be decreased.
     */
    @Test
    public void testMaskDecreaseWhenNotTooSoon() {
        long baseTime = 0L;
        long minDelay = 100L;
        long maxDelay = 800L;
        DefaultInvocationGate gate = new DefaultInvocationGate(minDelay, maxDelay, baseTime);

        // Force a mask increase first (same steps as previous test)
        for (int i = 0; i < 16; i++) {
            gate.isTooSoon(50L); // the 16th call triggers the increase
        }
        assertEquals(0x1F, gate.getMask());

        // At this point invocationCounter == 16
        // Choose a time beyond the current upper limit to trigger a decrease.
        long tooLate = gate.upperLimitForNoMaskMatch + 1; // > upper limit
        boolean result = gate.isTooSoon(tooLate);
        // The method returns false when it performed a decrease
        assertFalse("isTooSoon must return false when a decrease happens", result);

        // mask should have been shifted right by 2 bits: 0x1F >>> 2 == 0x7
        assertEquals(0x7, gate.getMask());

        // limits must be refreshed again
        assertEquals(tooLate + minDelay, gate.lowerLimitForMaskMatch);
        assertEquals(tooLate + maxDelay, gate.upperLimitForNoMaskMatch);
    }

    /**
     * The mask must never grow beyond {@code MAX_MASK}.
     */
    @Test
    public void testMaskNeverExceedsMax() {
        long baseTime = 0L;
        long minDelay = 10L;   // small thresholds to keep the test fast
        long maxDelay = 20L;
        DefaultInvocationGate gate = new DefaultInvocationGate(minDelay, maxDelay, baseTime);

        // Repeatedly cause a mask‑match while providing a time that is earlier
        // than the lower limit, forcing an increase each time.
        while (gate.getMask() < DefaultInvocationGate.MAX_MASK) {
            // Ensure we are before the lower limit so that an increase is attempted.
            long time = gate.lowerLimitForMaskMatch - 1;
            // Fast‑forward the counter to the next mask‑match.
            long mask = gate.getMask();
            // The next mask‑match occurs when (counter & mask) == mask.
            // Since the counter is incremented on every call, a simple loop is enough.
            while (((gate.getInvocationCounter()) & mask) != mask) {
                gate.isTooSoon(time);
            }
            // Now we are at a mask‑match; call once more to trigger the increase.
            gate.isTooSoon(time);
        }

        assertEquals(DefaultInvocationGate.MAX_MASK, gate.getMask());

        // One more mask‑match attempt must *not* increase the mask beyond MAX_MASK.
        long time = gate.lowerLimitForMaskMatch - 1;
        // Advance counter to the next mask‑match
        long mask = gate.getMask();
        while (((gate.getInvocationCounter()) & mask) != mask) {
            gate.isTooSoon(time);
        }
        // This call would try to increase the mask, but it must stay at MAX_MASK.
        gate.isTooSoon(time);
        assertEquals(DefaultInvocationGate.MAX_MASK, gate.getMask());
    }

    /**
     * Verify that the invocation counter is incremented on every call,
     * regardless of mask matches or time checks.
     */
    @Test
    public void testInvocationCounterProgression() {
        DefaultInvocationGate gate = new DefaultInvocationGate(100L, 800L, 0L);
        long expectedCounter = 0L;

        // 5 arbitrary calls with a time that does not trigger increase/decrease
        for (int i = 0; i < 5; i++) {
            gate.isTooSoon(200L);
            expectedCounter++;
            assertEquals(expectedCounter, gate.getInvocationCounter());
        }

        // Force a mask‑match (counter == 15) and verify counter still increments
        while (gate.getInvocationCounter() < 15L) {
            gate.isTooSoon(200L);
            expectedCounter++;
        }
        // This call is the 16th (mask‑match)
        gate.isTooSoon(50L); // time < lower limit to cause increase
        expectedCounter++;
        assertEquals(expectedCounter, gate.getInvocationCounter());
    }

    /**
     * Test the boolean return values of {@code isTooSoon} for the three
     * possible execution paths.
     */
    @Test
    public void testIsTooSoonReturnValues() {
        DefaultInvocationGate gate = new DefaultInvocationGate(100L, 800L, 0L);

        // Path 1: maskMatch == false, time within limits → should return true
        assertTrue(gate.isTooSoon(200L));

        // Advance counter to a mask‑match (counter == 15)
        while (((gate.getInvocationCounter()) & gate.getMask()) != gate.getMask()) {
            gate.isTooSoon(200L);
        }
        // Path 2: maskMatch == true → should return false (even if time is early)
        assertFalse(gate.isTooSoon(50L));

        // After the increase the limits have moved forward; now supply a time
        // greater than the upper limit while maskMatch == false → should return false.
        long tooLate = gate.upperLimitForNoMaskMatch + 1;
        // Ensure the next call is *not* a mask‑match
        while (((gate.getInvocationCounter()) & gate.getMask()) == gate.getMask()) {
            gate.isTooSoon(gate.lowerLimitForMaskMatch - 1);
        }
        assertFalse(gate.isTooSoon(tooLate));
    }
}
