package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Comprehensive JUnit4 tests for {@link DefaultInvocationGate}.
 */
public class DefaultInvocationGateTest {

    /**
     * Utility to set a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Utility to get a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Test that when a mask match occurs and the call is made before the
     * lower limit, the mask is increased correctly.
     */
    @Test
    public void testMaskIncreaseWhenTooSoon() {
        // use small thresholds to keep numbers simple
        long minDelay = 10L;
        long maxDelay = 80L;
        long startTime = 0L;
        DefaultInvocationGate gate = new DefaultInvocationGate(minDelay, maxDelay, startTime);

        // Force a mask‑match on the next call
        // mask is 0xF, so we set invocationCounter to 0xF (15)
        setPrivateField(gate, "invocationCounter", 15L);
        // lower limit = startTime + minDelay = 10
        // Call with a time that is BEFORE the lower limit so increaseMask() is triggered
        boolean result = gate.isTooSoon(5L);

        // The method should return false because a mask match occurred
        assertFalse("isTooSoon should return false on mask match", result);

        // Expected new mask = (0xF << 1) | 1 = 0x1F (31)
        long expectedMask = (DefaultInvocationGate.DEFAULT_MASK << 1) | 1;
        assertEquals("Mask should have increased", expectedMask, gate.getMask());

        // Verify that limits have been updated to currentTime + thresholds
        assertEquals("lowerLimitForMaskMatch should be updated",
                5L + minDelay, getPrivateField(gate, "lowerLimitForMaskMatch"));
        assertEquals("upperLimitForNoMaskMatch should be updated",
                5L + maxDelay, getPrivateField(gate, "upperLimitForNoMaskMatch"));
    }

    /**
     * Test that when no mask match occurs and the call is made after the
     * upper limit, the mask is decreased correctly.
     */
    @Test
    public void testMaskDecreaseWhenTooLate() {
        long minDelay = 10L;
        long maxDelay = 80L;
        long startTime = 0L;
        DefaultInvocationGate gate = new DefaultInvocationGate(minDelay, maxDelay, startTime);

        // Ensure the next call does NOT produce a mask match.
        // Set invocationCounter to 0 (0 & 0xF != 0xF)
        setPrivateField(gate, "invocationCounter", 0L);

        // Call with a time after the upper limit (upper = startTime + maxDelay = 80)
        boolean result = gate.isTooSoon(100L);

        // The method should return false because it performed a decrease
        assertFalse("isTooSoon should return false when too late and mask not matched", result);

        // Expected new mask = 0xF >>> 2 = 0x3
        long expectedMask = DefaultInvocationGate.DEFAULT_MASK >>> DefaultInvocationGate.MASK_DECREASE_RIGHT_SHIFT_COUNT;
        assertEquals("Mask should have decreased", expectedMask, gate.getMask());

        // Verify limits are updated after the decrease
        assertEquals("lowerLimitForMaskMatch should be updated after decrease",
                100L + minDelay, getPrivateField(gate, "lowerLimitForMaskMatch"));
        assertEquals("upperLimitForNoMaskMatch should be updated after decrease",
                100L + maxDelay, getPrivateField(gate, "upperLimitForNoMaskMatch"));
    }

    /**
     * Test that the mask never grows beyond {@code MAX_MASK}.
     */
    @Test
    public void testMaskNeverExceedsMaxMask() {
        long minDelay = 10L;
        long maxDelay = 80L;
        long startTime = 0L;
        DefaultInvocationGate gate = new DefaultInvocationGate(minDelay, maxDelay, startTime);

        // Directly set mask close to the maximum (0x8000)
        long nearMaxMask = 0x8000L;
        setPrivateField(gate, "mask", nearMaxMask);

        // Force a mask match: set invocationCounter so that (counter & mask) == mask
        // Since mask is a power of two minus 1? Not exactly, but we can set counter = mask
        setPrivateField(gate, "invocationCounter", nearMaxMask);

        // Call with time before lower limit to try to increase the mask
        boolean result = gate.isTooSoon(5L);

        // Result should be false (mask match)
        assertFalse("isTooSoon should return false on mask match even when mask is near max", result);

        // Mask must stay at MAX_MASK (0xFFFF) or the current near‑max value if increase would overflow.
        // The increase algorithm left‑shifts and ORs 1; for 0x8000 it would become 0x10001 which exceeds MAX_MASK,
        // so the method should leave the mask unchanged.
        assertEquals("Mask must not exceed MAX_MASK", nearMaxMask, gate.getMask());
    }

    /**
     * Verify the boolean contract of {@link DefaultInvocationGate#isTooSoon(long)}:
     * <ul>
     *   <li>returns {@code false} on a mask match</li>
     *   <li>returns {@code true} when no match and not too late</li>
     *   <li>returns {@code false} when no match and too late (causing a decrease)</li>
     * </ul>
     */
    @Test
    public void testIsTooSoonReturnValues() {
        long minDelay = 10L;
        long maxDelay = 80L;
        long startTime = 0L;
        DefaultInvocationGate gate = new DefaultInvocationGate(minDelay, maxDelay, startTime);

        // 1️⃣ Mask match case
        setPrivateField(gate, "invocationCounter", DefaultInvocationGate.DEFAULT_MASK); // counter = 0xF
        boolean maskMatchResult = gate.isTooSoon(5L); // before lower limit => increaseMask() called
        assertFalse("Mask match should cause isTooSoon to return false", maskMatchResult);

        // 2️⃣ No match, not too late
        setPrivateField(gate, "invocationCounter", 0L); // ensure no match
        // advance time but stay within upper limit
        boolean notTooLateResult = gate.isTooSoon(20L);
        assertTrue("No match and within limits should return true", notTooLateResult);

        // 3️⃣ No match, too late
        setPrivateField(gate, "invocationCounter", 0L); // ensure no match again
        // time beyond upper limit (startTime + maxDelay = 80)
        boolean tooLateResult = gate.isTooSoon(200L);
        assertFalse("No match and after upper limit should return false", tooLateResult);
    }

    /**
     * Ensure {@link DefaultInvocationGate#getInvocationCounter()} reflects the number
     * of times {@code isTooSoon} has been invoked (including the internal post‑increment).
     */
    @Test
    public void testInvocationCounterAdvances() {
        DefaultInvocationGate gate = new DefaultInvocationGate();
        long before = gate.getInvocationCounter();

        // Call a few times
        gate.isTooSoon(0L);
        gate.isTooSoon(0L);
        gate.isTooSoon(0L);

        long after = gate.getInvocationCounter();
        assertEquals("Invocation counter should have increased by 3", before + 3, after);
    }
}
