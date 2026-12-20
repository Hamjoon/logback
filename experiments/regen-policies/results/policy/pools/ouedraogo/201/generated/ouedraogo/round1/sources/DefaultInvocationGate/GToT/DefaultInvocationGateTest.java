package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DefaultInvocationGateTest {

    /** Helper to create a gate with deterministic time limits. */
    private DefaultInvocationGate newGate(long now, long minDelay, long maxDelay) {
        return new DefaultInvocationGate(minDelay, maxDelay, now);
    }

    @Test
    public void testDefaultConstructorInitialState() {
        long now = System.currentTimeMillis();
        DefaultInvocationGate gate = new DefaultInvocationGate();

        // mask should be the default value 0xF
        assertThat(gate.getMask(), is((long) DefaultInvocationGate.DEFAULT_MASK));

        // invocation counter starts at 0
        assertThat(gate.getInvocationCounter(), is(0L));

        // lower/upper limits are based on the construction time
        // we cannot access the exact construction moment, but we can assert
        // that the lower limit is greater than now and less than now + minDelay*2
        assertTrue(gate.lowerLimitForMaskMatch > now);
        assertTrue(gate.upperLimitForNoMaskMatch > now);
        assertTrue(gate.lowerLimitForMaskMatch < now + DefaultInvocationGate.MASK_INCREASE_THRESHOLD * 2);
        assertTrue(gate.upperLimitForNoMaskMatch < now + DefaultInvocationGate.MASK_DECREASE_THRESHOLD * 2);
    }

    @Test
    public void testIsTooSoon_MaskMatch_IncreaseMaskWhenTooSoon() {
        long now = 0L;
        long minDelay = 100L;
        long maxDelay = 800L;
        DefaultInvocationGate gate = newGate(now, minDelay, maxDelay);

        // force mask to a small value so we can trigger a match
        gate.mask = 0x1L;                // binary 1
        gate.invocationCounter = 0x1L;  // (invocationCounter & mask) == mask

        // current time is BEFORE the lower limit → mask should increase
        long currentTime = 50L; // < lowerLimit (now + minDelay = 100)

        boolean result = gate.isTooSoon(currentTime);

        // maskMatch was true, so result must be false (i.e., !maskMatch)
        assertFalse(result);

        // mask should have been increased: (1 << 1) | 1 = 3
        assertThat(gate.getMask(), is(3L));

        // limits must have been refreshed
        assertThat(gate.lowerLimitForMaskMatch, is(currentTime + minDelay));
        assertThat(gate.upperLimitForNoMaskMatch, is(currentTime + maxDelay));
    }

    @Test
    public void testIsTooSoon_MaskMatch_NoIncreaseWhenNotTooSoon() {
        long now = 0L;
        long minDelay = 100L;
        long maxDelay = 800L;
        DefaultInvocationGate gate = newGate(now, minDelay, maxDelay);

        gate.mask = 0x1L;
        gate.invocationCounter = 0x1L; // causes maskMatch

        // current time is AFTER the lower limit → mask should stay unchanged
        long currentTime = 150L; // > lowerLimit (now + minDelay = 100)

        boolean result = gate.isTooSoon(currentTime);

        assertFalse(result); // still !maskMatch
        assertThat(gate.getMask(), is(0x1L)); // unchanged

        // limits refreshed
        assertThat(gate.lowerLimitForMaskMatch, is(currentTime + minDelay));
        assertThat(gate.upperLimitForNoMaskMatch, is(currentTime + maxDelay));
    }

    @Test
    public void testIsTooSoon_NoMaskMatch_DecreaseMaskWhenTooLate() {
        long now = 0L;
        long minDelay = 100L;
        long maxDelay = 800L;
        DefaultInvocationGate gate = newGate(now, minDelay, maxDelay);

        gate.mask = 0x8L;               // 1000b
        gate.invocationCounter = 0L;   // (0 & 8) != 8 → maskMatch == false

        // current time AFTER the upper limit → mask should decrease
        long currentTime = 900L; // > upperLimit (now + maxDelay = 800)

        boolean result = gate.isTooSoon(currentTime);

        // when maskMatch is false and we decreased, method returns false
        assertFalse(result);

        // mask should be shifted right by 2 (MASK_DECREASE_RIGHT_SHIFT_COUNT)
        // 0x8 >>> 2 = 0x2
        assertThat(gate.getMask(), is(0x2L));

        // limits refreshed
        assertThat(gate.lowerLimitForMaskMatch, is(currentTime + minDelay));
        assertThat(gate.upperLimitForNoMaskMatch, is(currentTime + maxDelay));
    }

    @Test
    public void testIsTooSoon_NoMaskMatch_NoDecreaseWhenWithinWindow() {
        long now = 0L;
        long minDelay = 100L;
        long maxDelay = 800L;
        DefaultInvocationGate gate = newGate(now, minDelay, maxDelay);

        gate.mask = 0x8L;
        gate.invocationCounter = 0L; // maskMatch == false

        // current time BEFORE the upper limit → no decrease, return true
        long currentTime = 400L; // < upperLimit (now + maxDelay = 800)

        boolean result = gate.isTooSoon(currentTime);

        assertTrue(result); // !maskMatch == true, no decrease performed
        assertThat(gate.getMask(), is(0x8L)); // unchanged
    }

    @Test
    public void testIncreaseMaskDoesNotOverflowBeyondMaxMask() {
        long now = 0L;
        long minDelay = 100L;
        long maxDelay = 800L;
        DefaultInvocationGate gate = newGate(now, minDelay, maxDelay);

        // set mask to MAX_MASK
        gate.mask = DefaultInvocationGate.MAX_MASK;
        gate.invocationCounter = DefaultInvocationGate.MAX_MASK; // cause maskMatch

        // current time before lower limit → would try to increase
        long currentTime = 50L; // < lowerLimit (now + minDelay)

        boolean result = gate.isTooSoon(currentTime);

        // mask should stay at MAX_MASK
        assertThat(gate.getMask(), is((long) DefaultInvocationGate.MAX_MASK));
        assertFalse(result);
    }

    @Test
    public void testDecreaseMaskShiftBehaviour() {
        long now = 0L;
        long minDelay = 100L;
        long maxDelay = 800L;
        DefaultInvocationGate gate = newGate(now, minDelay, maxDelay);

        // set a mask where the shift is observable
        gate.mask = 0x10L; // binary 1 0000
        gate.invocationCounter = 0L; // maskMatch false

        // force a "too late" situation to trigger decrease
        long currentTime = 900L; // > upperLimit

        boolean result = gate.isTooSoon(currentTime);

        assertFalse(result);
        // 0x10 >>> 2 = 0x4
        assertThat(gate.getMask(), is(0x4L));
    }

    @Test
    public void testInvocationCounterIsMonotonicallyIncreasing() {
        long now = 0L;
        long minDelay = 100L;
        long maxDelay = 800L;
        DefaultInvocationGate gate = newGate(now, minDelay, maxDelay);

        // call isTooSoon several times and verify the counter increments
        for (int i = 0; i < 10; i++) {
            gate.isTooSoon(now + i * 10);
        }
        assertThat(gate.getInvocationCounter(), is(10L));
    }
}
