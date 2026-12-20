package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Comprehensive JUnit 4 test suite for {@link DefaultInvocationGate}.
 * The tests cover:
 * <ul>
 *   <li>Public API contract</li>
 *   <li>Mask increase logic</li>
 *   <li>Mask decrease logic</li>
 *   <li>Boundary conditions (max mask, mask becoming zero)</li>
 *   <li>Invocation counter behaviour</li>
 *   <li>Constructor limit initialisation</li>
 * </ul>
 */
public class DefaultInvocationGateTest {

    // -------------------------------------------------------------------------
    // Helper utilities
    // -------------------------------------------------------------------------

    /**
     * Uses reflection to set a private long field on the given object.
     */
    private static void setPrivateLongField(Object target, String fieldName, long value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.setLong(target, value);
    }

    /**
     * Uses reflection to read a private long field on the given object.
     */
    private static long getPrivateLongField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.getLong(target);
    }

    // -------------------------------------------------------------------------
    // 1. Basic contract tests for public methods
    // -------------------------------------------------------------------------

    @Test
    public void testDefaultConstructorInitialisesLimits() {
        long now = System.currentTimeMillis();
        DefaultInvocationGate gate = new DefaultInvocationGate();
        // The constructor uses the current system time; we cannot predict the exact value,
        // but we can assert that the upper limit is greater than the lower limit.
        assertTrue(gate.lowerLimitForMaskMatch > now);
        assertTrue(gate.upperLimitForNoMaskMatch > gate.lowerLimitForMaskMatch);
    }

    @Test
    public void testParameterizedConstructorInitialisesLimitsCorrectly() {
        long base = 0L;
        long minDelay = 100L;
        long maxDelay = 800L;
        DefaultInvocationGate gate = new DefaultInvocationGate(minDelay, maxDelay, base);
        assertEquals(base + minDelay, gate.lowerLimitForMaskMatch);
        assertEquals(base + maxDelay, gate.upperLimitForNoMaskMatch);
    }

    @Test
    public void testIsTooSoonFirstCallReturnsTrueAndCounterIncrements() {
        DefaultInvocationGate gate = new DefaultInvocationGate();
        long before = gate.getInvocationCounter();
        boolean result = gate.isTooSoon(System.currentTimeMillis());
        assertTrue("First call should not be throttled", result);
        assertEquals("Invocation counter must increase by 1", before + 1, gate.getInvocationCounter());
    }

    @Test
    public void testGetInvocationCounterReflectsPostIncrementValue() {
        DefaultInvocationGate gate = new DefaultInvocationGate();
        long start = gate.getInvocationCounter();
        gate.isTooSoon(System.currentTimeMillis()); // increments counter
        assertEquals(start + 1, gate.getInvocationCounter());
    }

    // -------------------------------------------------------------------------
    // 2. Mask increase scenario (maskMatch == true && currentTime < lowerLimit)
    // -------------------------------------------------------------------------

    @Test
    public void testMaskIncreaseWhenTooSoon() throws Exception {
        long minDelay = 100L;
        long maxDelay = 800L;
        long base = 0L;
        DefaultInvocationGate gate = new DefaultInvocationGate(minDelay, maxDelay, base);

        // Advance the invocationCounter so that (counter & mask) == mask.
        // With default mask = 0xF, we need lower 4 bits all set i.e. counter == 15.
        for (int i = 0; i < 15; i++) {
            gate.isTooSoon(base + minDelay + 1); // any time within limits, result not important
        }
        assertEquals(15L, gate.getInvocationCounter());

        // Verify mask before increase
        assertEquals(DefaultInvocationGate.DEFAULT_MASK, gate.getMask());

        // Call with a time *earlier* than the lower limit to trigger increase
        long earlyTime = base + 50L; // < lowerLimit (base + minDelay = 100)
        boolean result = gate.isTooSoon(earlyTime);

        // maskMatch == true, therefore method returns false
        assertFalse("When mask matches, isTooSoon must return false", result);
        // Mask should have been increased: (0xF << 1) | 1 = 0x1F
        assertEquals(0x1FL, gate.getMask());
        // Limits must be updated to the earlyTime + thresholds
        assertEquals(earlyTime + minDelay, gate.lowerLimitForMaskMatch);
        assertEquals(earlyTime + maxDelay, gate.upperLimitForNoMaskMatch);
    }

    // -------------------------------------------------------------------------
    // 3. Mask decrease scenario (maskMatch == false && currentTime > upperLimit)
    // -------------------------------------------------------------------------

    @Test
    public void testMaskDecreaseWhenTooLate() throws Exception {
        long minDelay = 100L;
        long maxDelay = 800L;
        long base = 0L;
        DefaultInvocationGate gate = new DefaultInvocationGate(minDelay, maxDelay, base);

        // Ensure a regular (non‑matching) call first so that maskMatch == false
        boolean first = gate.isTooSoon(base + minDelay + 1);
        assertTrue(first); // normal path

        // Now invoke with a time far beyond the upper limit to trigger a decrease
        long lateTime = base + 2000L; // > upperLimit (base + maxDelay = 800)
        boolean result = gate.isTooSoon(lateTime);

        // maskMatch == false and we decreased, method returns false
        assertFalse("When too late, isTooSoon must return false", result);
        // Default mask 0xF >>> 2 = 0x3
        assertEquals(0x3L, gate.getMask());

        // Limits must have been refreshed to the lateTime + thresholds
        assertEquals(lateTime + minDelay, gate.lowerLimitForMaskMatch);
        assertEquals(lateTime + maxDelay, gate.upperLimitForNoMaskMatch);
    }

    // -------------------------------------------------------------------------
    // 4. Edge case: mask should never exceed MAX_MASK (0xFFFF)
    // -------------------------------------------------------------------------

    @Test
    public void testMaskDoesNotExceedMaximum() throws Exception {
        DefaultInvocationGate gate = new DefaultInvocationGate();

        // Force the mask to be just below the maximum using reflection
        setPrivateLongField(gate, "mask", 0xFFFEL); // 0xFFFE <<1 |1 would become 0x1FFFD, but we expect clamping

        // Prepare a matching invocation counter
        // With mask 0xFFFE, we need lower bits all set -> counter must have bits 0..15 all 1 except LSB = 0.
        // Simplify by setting invocationCounter directly to mask value (so (counter & mask) == mask)
        setPrivateLongField(gate, "invocationCounter", 0xFFFE);

        // Use a time earlier than lower limit to attempt an increase
        long early = gate.lowerLimitForMaskMatch - 1;
        boolean result = gate.isTooSoon(early);

        // Because maskMatch is true, result should be false
        assertFalse(result);

        // Mask must stay at MAX_MASK (0xFFFF) and not overflow
        assertEquals(DefaultInvocationGate.MAX_MASK, gate.getMask());
    }

    // -------------------------------------------------------------------------
    // 5. Edge case: mask can become zero after successive decreases
    // -------------------------------------------------------------------------

    @Test
    public void testMaskCanBecomeZeroAfterDecreases() throws Exception {
        DefaultInvocationGate gate = new DefaultInvocationGate();

        // Set mask to a small value that will become zero after shift
        setPrivateLongField(gate, "mask", 0x1L); // binary 1

        // Ensure we are in the “too late” region to trigger a decrease
        long late = gate.upperLimitForNoMaskMatch + 1;
        boolean result = gate.isTooSoon(late);

        assertFalse(result);
        assertEquals(0L, gate.getMask()); // after >>>2, 1 becomes 0
    }

    // -------------------------------------------------------------------------
    // 6. Verify that updateLimits is correctly applied in both branches
    // -------------------------------------------------------------------------

    @Test
    public void testLimitsAreUpdatedOnBothIncreaseAndDecrease() throws Exception {
        long minDelay = 50L;
        long maxDelay = 200L;
        long base = 0L;
        DefaultInvocationGate gate = new DefaultInvocationGate(minDelay, maxDelay, base);

        // --- Scenario A: increase (maskMatch true, early time) ---
        // Move counter to a matching value
        for (int i = 0; i < 15; i++) {
            gate.isTooSoon(base + minDelay + 1);
        }
        long early = base + 10L; // < lower limit (base + 50)
        gate.isTooSoon(early);
        assertEquals(early + minDelay, gate.lowerLimitForMaskMatch);
        assertEquals(early + maxDelay, gate.upperLimitForNoMaskMatch);

        // --- Scenario B: decrease (maskMatch false, late time) ---
        long later = gate.upperLimitForNoMaskMatch + 500L;
        gate.isTooSoon(later);
        assertEquals(later + minDelay, gate.lowerLimitForMaskMatch);
        assertEquals(later + maxDelay, gate.upperLimitForNoMaskMatch);
    }
}
