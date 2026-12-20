package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DefaultInvocationGateTest {

    /* -------------------------------------------------------------
     *  Helper methods
     * ------------------------------------------------------------- */

    /**
     * Creates a gate with deterministic thresholds and sets the internal
     * time‑limits so that the next call to {@code isTooSoon} can be forced
     * into a specific branch.
     */
    private DefaultInvocationGate createGate(long minDelay, long maxDelay, long baseTime) {
        return new DefaultInvocationGate(minDelay, maxDelay, baseTime);
    }

    /* -------------------------------------------------------------
     *  Public method tests – basic functionality
     * ------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorInitialisesFields() {
        DefaultInvocationGate gate = new DefaultInvocationGate();
        // default mask is 0xF
        assertThat(gate.getMask(), is((long) DefaultInvocationGate.DEFAULT_MASK));
        // invocation counter starts at 0
        assertThat(gate.getInvocationCounter(), is(0L));
    }

    @Test
    public void testParameterizedConstructorSetsLimitsCorrectly() {
        long now = System.currentTimeMillis();
        long min = 50L;
        long max = 400L;
        DefaultInvocationGate gate = new DefaultInvocationGate(min, max, now);
        assertThat(gate.lowerLimitForMaskMatch, is(now + min));
        assertThat(gate.upperLimitForNoMaskMatch, is(now + max));
    }

    @Test
    public void testGetInvocationCounterIncrementsOnEachCall() {
        DefaultInvocationGate gate = new DefaultInvocationGate();
        long before = gate.getInvocationCounter();
        gate.isTooSoon(System.currentTimeMillis());
        assertThat(gate.getInvocationCounter(), is(before + 1));
        gate.isTooSoon(System.currentTimeMillis());
        assertThat(gate.getInvocationCounter(), is(before + 2));
    }

    @Test
    public void testIsTooSoonReturnsFalseWhenMaskMatches() {
        // Force a mask‑match on the first call
        DefaultInvocationGate gate = new DefaultInvocationGate();
        gate.invocationCounter = gate.getMask(); // ensures (counter & mask) == mask
        long current = System.currentTimeMillis();
        // make sure we are NOT “too soon” (so increaseMask is NOT triggered)
        gate.lowerLimitForMaskMatch = current + 10_000;
        boolean result = gate.isTooSoon(current);
        assertFalse(result); // maskMatch → !maskMatch == false
        // mask should stay unchanged because currentTime >= lowerLimit was false
        assertThat(gate.getMask(), is((long) DefaultInvocationGate.DEFAULT_MASK));
    }

    @Test
    public void testIsTooSoonReturnsTrueWhenNoMaskMatchAndWithinLimits() {
        DefaultInvocationGate gate = new DefaultInvocationGate();
        // Ensure mask does NOT match
        gate.invocationCounter = 0;
        long current = System.currentTimeMillis();
        // place current time between the two limits
        gate.lowerLimitForMaskMatch = current - 1000;
        gate.upperLimitForNoMaskMatch = current + 1000;
        boolean result = gate.isTooSoon(current);
        assertTrue(result); // normal path – work should continue
        // mask must stay the same
        assertThat(gate.getMask(), is((long) DefaultInvocationGate.DEFAULT_MASK));
    }

    /* -------------------------------------------------------------
     *  Edge‑case tests – mask increase / decrease logic
     * ------------------------------------------------------------- */

    @Test
    public void testIncreaseMaskWhenTooSoon() {
        DefaultInvocationGate gate = new DefaultInvocationGate();
        long originalMask = gate.getMask(); // 0xF
        // Force a mask‑match: set counter so that (counter & mask) == mask
        gate.invocationCounter = originalMask;
        long current = System.currentTimeMillis();
        // current time is BEFORE the lower limit → increaseMask should fire
        gate.lowerLimitForMaskMatch = current + 1000;
        gate.isTooSoon(current);
        long expectedMask = (originalMask << 1) | 1; // 0x1F
        assertThat(gate.getMask(), is(expectedMask));
    }

    @Test
    public void testIncreaseMaskDoesNotExceedMaxMask() {
        DefaultInvocationGate gate = new DefaultInvocationGate();
        // Manually set mask close to MAX_MASK
        gate.mask = DefaultInvocationGate.MAX_MASK - 1; // 0xFFFE
        // Force a mask‑match
        gate.invocationCounter = gate.mask;
        long current = System.currentTimeMillis();
        // make it “too soon” to trigger increase
        gate.lowerLimitForMaskMatch = current + 1000;
        gate.isTooSoon(current);
        // Mask must not go beyond MAX_MASK (0xFFFF)
        assertThat(gate.getMask(), is((long) DefaultInvocationGate.MAX_MASK));
        // Second increase attempt should leave mask unchanged
        gate.invocationCounter = gate.mask;
        gate.lowerLimitForMaskMatch = current + 1000;
        gate.isTooSoon(current);
        assertThat(gate.getMask(), is((long) DefaultInvocationGate.MAX_MASK));
    }

    @Test
    public void testDecreaseMaskWhenInvocationIsTooLate() {
        DefaultInvocationGate gate = new DefaultInvocationGate();
        long originalMask = gate.getMask(); // 0xF
        // Ensure mask does NOT match
        gate.invocationCounter = 0;
        long current = System.currentTimeMillis();
        // Set upper limit in the past so that we are “too late”
        gate.upperLimitForNoMaskMatch = current - 10;
        boolean result = gate.isTooSoon(current);
        // DecreaseMask returns false explicitly
        assertFalse(result);
        long expectedMask = originalMask >>> DefaultInvocationGate.MASK_DECREASE_RIGHT_SHIFT_COUNT; // 0x3
        assertThat(gate.getMask(), is(expectedMask));
    }

    @Test
    public void testDecreaseMaskHandlesZeroGracefully() {
        DefaultInvocationGate gate = new DefaultInvocationGate();
        gate.mask = 0; // edge case: mask already zero
        gate.invocationCounter = 0;
        long current = System.currentTimeMillis();
        gate.upperLimitForNoMaskMatch = current - 1;
        gate.isTooSoon(current);
        // Shifting zero should stay zero
        assertThat(gate.getMask(), is(0L));
    }

    @Test
    public void testMaskIncreaseAndDecreaseSequence() {
        DefaultInvocationGate gate = new DefaultInvocationGate();
        // Step 1 – increase mask twice
        for (int i = 0; i < 2; i++) {
            gate.invocationCounter = gate.getMask(); // force match
            long now = System.currentTimeMillis();
            gate.lowerLimitForMaskMatch = now + 1000; // too soon → increase
            gate.isTooSoon(now);
        }
        long afterIncrease = gate.getMask();
        // Expected mask: start 0xF → 0x1F → 0x3F
        assertThat(afterIncrease, is(0x3FL));

        // Step 2 – decrease mask
        gate.invocationCounter = 0; // ensure no match
        long later = System.currentTimeMillis();
        gate.upperLimitForNoMaskMatch = later - 1; // too late → decrease
        gate.isTooSoon(later);
        long afterDecrease = gate.getMask();
        // 0x3F >>> 2 = 0xF
        assertThat(afterDecrease, is(0xFL));
    }

    /* -------------------------------------------------------------
     *  Additional sanity checks
     * ------------------------------------------------------------- */

    @Test
    public void testIsTooSoonHandlesNegativeCurrentTime() {
        DefaultInvocationGate gate = new DefaultInvocationGate();
        gate.invocationCounter = 0;
        long negativeTime = -123456789L;
        // Place limits far in the future so that we are inside the window
        gate.lowerLimitForMaskMatch = negativeTime - 1000;
        gate.upperLimitForNoMaskMatch = negativeTime + 1000;
        boolean result = gate.isTooSoon(negativeTime);
        // No mask match, within limits → should return true
        assertTrue(result);
    }

    @Test
    public void testInvocationCounterWrapsCorrectlyAtLong.MAX_VALUE() {
        DefaultInvocationGate gate = new DefaultInvocationGate();
        gate.invocationCounter = Long.MAX_VALUE - 1;
        gate.isTooSoon(System.currentTimeMillis()); // counter becomes MAX_VALUE
        assertThat(gate.getInvocationCounter(), is(Long.MAX_VALUE));
        gate.isTooSoon(System.currentTimeMillis()); // counter overflows to MIN_VALUE
        assertThat(gate.getInvocationCounter(), is(Long.MIN_VALUE));
    }
}
