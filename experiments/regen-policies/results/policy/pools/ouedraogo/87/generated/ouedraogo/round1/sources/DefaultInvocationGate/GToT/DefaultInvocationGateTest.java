package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Comprehensive JUnit‑4 test suite for {@link DefaultInvocationGate}.
 *
 * The suite covers:
 *   • basic construction and default values,
 *   • normal behaviour of {@link #isTooSoon(long)},
 *   • edge cases for mask increase/decrease,
 *   • overflow of the invocation counter,
 *   • handling of unusual time arguments.
 *
 * The test class resides in the same package as the class under test,
 * therefore it can access package‑private members directly (or via reflection).
 */
public class DefaultInvocationGateTest {

    // -----------------------------------------------------------------------
    // Helper utilities (reflection based) ----------------------------------
    // -----------------------------------------------------------------------

    private static void setPrivateField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static long getPrivateFieldLong(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.getLong(target);
    }

    // -----------------------------------------------------------------------
    // 1. Constructor tests ----------------------------------------------------
    // -----------------------------------------------------------------------

    @Test
    public void defaultConstructor_initialisesMaskAndLimits() {
        long now = System.currentTimeMillis();
        DefaultInvocationGate gate = new DefaultInvocationGate();

        // default mask is 0xF
        assertEquals(0xF, gate.getMask());

        // limits must be now + thresholds (allow a small delta because the
        // constructor reads System.currentTimeMillis() twice)
        long lower = gate.lowerLimitForMaskMatch;
        long upper = gate.upperLimitForNoMaskMatch;

        assertTrue(lower >= now);
        assertTrue(upper >= lower);
        assertEquals(DefaultInvocationGate.MASK_INCREASE_THRESHOLD, lower - now);
        assertEquals(DefaultInvocationGate.MASK_DECREASE_THRESHOLD, upper - now);
    }

    @Test
    public void parameterisedConstructor_respectsSuppliedValues() {
        long now = 1_234_567L;
        long min = 50L;
        long max = 400L;
        DefaultInvocationGate gate = new DefaultInvocationGate(min, max, now);

        assertEquals(0xF, gate.getMask()); // mask is always default at construction
        assertEquals(now + min, gate.lowerLimitForMaskMatch);
        assertEquals(now + max, gate.upperLimitForNoMaskMatch);
    }

    // -----------------------------------------------------------------------
    // 2. Basic isTooSoon behaviour --------------------------------------------
    // -----------------------------------------------------------------------

    @Test
    public void isTooSoon_returnsTrueWhenMaskDoesNotMatch() {
        // mask = 0xF (binary 1111). The first 15 calls will NOT match.
        DefaultInvocationGate gate = new DefaultInvocationGate();
        long now = System.currentTimeMillis();

        for (int i = 0; i < 15; i++) {
            assertTrue("Invocation " + i + " should be 'too soon'", gate.isTooSoon(now));
        }

        // 16th call: (15 & 0xF) == 0xF  -> maskMatch == true,
        // so method returns false (work should NOT be skipped)
        assertFalse(gate.isTooSoon(now));
    }

    @Test
    public void getInvocationCounter_countsCalls() {
        DefaultInvocationGate gate = new DefaultInvocationGate();
        long now = System.currentTimeMillis();

        assertEquals(0L, gate.getInvocationCounter());

        gate.isTooSoon(now);
        assertEquals(1L, gate.getInvocationCounter());

        gate.isTooSoon(now);
        assertEquals(2L, gate.getInvocationCounter());
    }

    // -----------------------------------------------------------------------
    // 3. Mask increase edge cases ---------------------------------------------
    // -----------------------------------------------------------------------

    @Test
    public void maskIncreasesWhenMatchOccursTooEarly() throws Exception {
        // Arrange: set limits far in the future so the "too early" branch is taken
        DefaultInvocationGate gate = new DefaultInvocationGate(1000L, 8000L, 0L);
        setPrivateField(gate, "lowerLimitForMaskMatch", 10_000L); // far ahead

        // Force a mask‑match: we need invocationCounter such that (counter & mask)==mask
        // With default mask 0xF the first matching counter is 15.
        setPrivateField(gate, "invocationCounter", 15L - 1); // after ++ it becomes 15

        // Act
        boolean result = gate.isTooSoon(5L); // currentTime < lowerLimitForMaskMatch

        // Assert
        assertFalse("When mask matches, work should NOT be skipped", result);
        // mask should have doubled + 1 = 0x1F
        assertEquals(0x1F, gate.getMask());
    }

    @Test
    public void maskDoesNotIncreaseBeyondMaxMask() throws Exception {
        DefaultInvocationGate gate = new DefaultInvocationGate(1L, 8L, 0L);
        // Directly set mask to MAX_MASK
        setPrivateField(gate, "mask", DefaultInvocationGate.MAX_MASK);
        // Force a mask‑match early
        setPrivateField(gate, "lowerLimitForMaskMatch", 10L);
        setPrivateField(gate, "invocationCounter", DefaultInvocationGate.MAX_MASK - 1);

        // isTooSoon will try to increase the mask but must stay at MAX_MASK
        gate.isTooSoon(5L);
        assertEquals(DefaultInvocationGate.MAX_MASK, gate.getMask());
    }

    // -----------------------------------------------------------------------
    // 4. Mask decrease edge cases ---------------------------------------------
    // -----------------------------------------------------------------------

    @Test
    public void maskDecreasesWhenCurrentTimeExceedsUpperLimit() throws Exception {
        DefaultInvocationGate gate = new DefaultInvocationGate(100L, 800L, 0L);
        // Set a known mask
        setPrivateField(gate, "mask", 0b1111_1111L); // 255
        // Force a non‑match and a time beyond the upper limit
        setPrivateField(gate, "upperLimitForNoMaskMatch", 50L);
        setPrivateField(gate, "invocationCounter", 0L); // non‑match on first call

        boolean result = gate.isTooSoon(100L); // > upperLimit -> decrease

        assertTrue("When we are too late the method should return true (skip work)", result);
        // mask should have been right‑shifted by 2 (>>>=2)
        assertEquals(0b0011_1111L, gate.getMask());
    }

    @Test
    public void maskDecreaseCanResultInZero() throws Exception {
        DefaultInvocationGate gate = new DefaultInvocationGate(1L, 8L, 0L);
        setPrivateField(gate, "mask", 0b10L); // 2
        // Force a decrease
        setPrivateField(gate, "upperLimitForNoMaskMatch", 0L);
        setPrivateField(gate, "invocationCounter", 0L); // non‑match

        gate.isTooSoon(10L); // > upper limit, triggers decrease
        assertEquals(0L, gate.getMask()); // 2 >>> 2 == 0
    }

    // -----------------------------------------------------------------------
    // 5. Invocation counter overflow -----------------------------------------
    // -----------------------------------------------------------------------

    @Test
    public void invocationCounter_overflowsGracefully() throws Exception {
        DefaultInvocationGate gate = new DefaultInvocationGate();
        // Set counter close to Long.MAX_VALUE
        setPrivateField(gate, "invocationCounter", Long.MAX_VALUE - 1);
        setPrivateField(gate, "mask", 0x0L); // mask 0 forces a match every call

        // First call: counter becomes Long.MAX_VALUE, maskMatch true -> returns false
        assertFalse(gate.isTooSoon(System.currentTimeMillis()));
        // Second call: counter wraps to Long.MIN_VALUE, maskMatch false -> returns true
        assertTrue(gate.isTooSoon(System.currentTimeMillis()));
        // No exception should be thrown
    }

    // -----------------------------------------------------------------------
    // 6. Unusual time arguments -----------------------------------------------
    // -----------------------------------------------------------------------

    @Test
    public void negativeCurrentTime_isHandled() throws Exception {
        DefaultInvocationGate gate = new DefaultInvocationGate(10L, 80L, 0L);
        // negative time is earlier than any limit → triggers increase if mask matches
        setPrivateField(gate, "invocationCounter", 15L - 1); // next call will match
        setPrivateField(gate, "lowerLimitForMaskMatch", 1000L); // far ahead

        boolean result = gate.isTooSoon(-5L);
        assertFalse(result); // mask matched, work should NOT be skipped
        // mask must have increased
        assertEquals(0x1F, gate.getMask());
    }

    @Test
    public void zeroThresholds_causeImmediateDecrease() throws Exception {
        // Both thresholds = 0 → limits are always equal to the supplied currentTime
        DefaultInvocationGate gate = new DefaultInvocationGate(0L, 0L, 0L);
        // Ensure a non‑match on first call (mask 0xF, counter 0)
        gate.isTooSoon(0L); // first call, returns true (skip)
        // Now upperLimit == lowerLimit == currentTime, next call with same time
        // will be considered "too late" and cause a decrease
        boolean result = gate.isTooSoon(0L);
        assertTrue(result);
        // mask should have been shifted right
        assertEquals(0x3, gate.getMask()); // 0xF >>> 2 = 0x3
    }

}
