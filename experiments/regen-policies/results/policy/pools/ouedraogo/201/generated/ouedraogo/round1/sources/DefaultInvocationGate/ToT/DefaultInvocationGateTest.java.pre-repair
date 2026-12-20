package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Comprehensive JUnit 4 test suite for {@link DefaultInvocationGate}.
 *
 * The tests cover:
 * <ul>
 *   <li>Default construction and initial mask value.</li>
 *   <li>Mask increase when the gate is invoked too soon.</li>
 *   <li>Mask decrease when the gate is invoked too late.</li>
 *   <li>Boundary conditions (mask does not exceed {@code MAX_MASK}).</li>
 *   <li>Correct update of the internal time limits.</li>
 *   <li>Proper advancement of {@code invocationCounter}.</li>
 * </ul>
 *
 * No external mocking frameworks are used; the class is exercised through
 * its public API and, where necessary, private fields are accessed via
 * reflection (which is allowed because it is part of the standard Java API).
 */
public class DefaultInvocationGateTest {

    // -------------------------------------------------------------------------
    // Helper methods for reflection access
    // -------------------------------------------------------------------------

    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static long getPrivateLongField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.getLong(target);
    }

    // -------------------------------------------------------------------------
    // 1. Default construction
    // -------------------------------------------------------------------------

    @Test
    public void testDefaultMaskIsInitializedCorrectly() {
        DefaultInvocationGate gate = new DefaultInvocationGate();
        assertEquals("Default mask should be DEFAULT_MASK",
                DefaultInvocationGate.DEFAULT_MASK, gate.getMask());
    }

    // -------------------------------------------------------------------------
    // 2. Mask increase when invocation is too soon
    // -------------------------------------------------------------------------

    @Test
    public void testIncreaseMaskWhenTooSoon() throws Exception {
        // Use small thresholds so we can control the limits manually
        long minDelay = 0L;
        long maxDelay = 0L;
        long now = System.currentTimeMillis();

        DefaultInvocationGate gate = new DefaultInvocationGate(minDelay, maxDelay, now);

        // Force a tiny mask (0x1) so that a mask match occurs on every odd call
        setPrivateField(gate, "mask", 0x1L);
        // Set the lower limit far in the future -> currentTime < lowerLimitForMaskMatch
        setPrivateField(gate, "lowerLimitForMaskMatch", now + 10_000L);
        // Ensure a mask match on the next call
        setPrivateField(gate, "invocationCounter", 1L); // (1 & 1) == 1

        boolean result = gate.isTooSoon(now);
        // maskMatch == true => method returns false
        assertFalse("When mask matches, isTooSoon should return false", result);

        // Mask should have been increased: (1 << 1) | 1 == 3
        assertEquals("Mask should have been increased to 0x3", 0x3L, gate.getMask());
    }

    // -------------------------------------------------------------------------
    // 3. Mask decrease when invocation is too late
    // -------------------------------------------------------------------------

    @Test
    public void testDecreaseMaskWhenTooLate() throws Exception {
        long minDelay = 0L;
        long maxDelay = 0L;
        long now = System.currentTimeMillis();

        DefaultInvocationGate gate = new DefaultInvocationGate(minDelay, maxDelay, now);

        // Set a larger mask that will be shifted right
        setPrivateField(gate, "mask", 0xF); // 1111b
        // Upper limit in the past -> currentTime > upperLimitForNoMaskMatch
        setPrivateField(gate, "upperLimitForNoMaskMatch", now - 1L);
        // Ensure the next call does NOT match the mask
        setPrivateField(gate, "invocationCounter", 0L); // (0 & 0xF) == 0 != 0xF

        boolean result = gate.isTooSoon(now);
        // After a decrease the method returns false (explicitly)
        assertFalse("When too late, isTooSoon should return false", result);

        // Mask should have been shifted right by 2 bits: 0xF >>> 2 == 0x3
        assertEquals("Mask should have been decreased to 0x3", 0x3L, gate.getMask());
    }

    // -------------------------------------------------------------------------
    // 4. Mask does not exceed MAX_MASK
    // -------------------------------------------------------------------------

    @Test
    public void testMaskNeverExceedsMaxMask() throws Exception {
        long minDelay = 0L;
        long maxDelay = 0L;
        long now = System.currentTimeMillis();

        DefaultInvocationGate gate = new DefaultInvocationGate(minDelay, maxDelay, now);

        // Set mask to MAX_MASK (0xFFFF) – the highest allowed value
        setPrivateField(gate, "mask", DefaultInvocationGate.MAX_MASK);
        // Force a mask match and a "too soon" situation
        setPrivateField(gate, "lowerLimitForMaskMatch", now + 10_000L);
        setPrivateField(gate, "invocationCounter", DefaultInvocationGate.MAX_MASK); // will match

        boolean result = gate.isTooSoon(now);
        assertFalse("When mask matches, isTooSoon should return false", result);
        // Mask must stay at MAX_MASK, no overflow
        assertEquals("Mask must remain at MAX_MASK after increase attempt",
                DefaultInvocationGate.MAX_MASK, gate.getMask());
    }

    // -------------------------------------------------------------------------
    // 5. updateLimits correctly recomputes the time windows
    // -------------------------------------------------------------------------

    @Test
    public void testUpdateLimitsAfterInvocation() throws Exception {
        long minDelay = 50L;
        long maxDelay = 400L;
        long start = System.currentTimeMillis();

        DefaultInvocationGate gate = new DefaultInvocationGate(minDelay, maxDelay, start);

        // Force a mask match to make the gate take the "maskMatch" branch
        setPrivateField(gate, "mask", 0x1L);
        setPrivateField(gate, "invocationCounter", 1L); // will match
        // Ensure we are *not* too soon (so increaseMask is not triggered)
        setPrivateField(gate, "lowerLimitForMaskMatch", start - 1L);

        boolean result = gate.isTooSoon(start);
        assertFalse("Mask match => result should be false", result);

        long expectedLower = start + minDelay;
        long expectedUpper = start + maxDelay;

        long actualLower = getPrivateLongField(gate, "lowerLimitForMaskMatch");
        long actualUpper = getPrivateLongField(gate, "upperLimitForNoMaskMatch");

        assertEquals("lowerLimitForMaskMatch should be updated", expectedLower, actualLower);
        assertEquals("upperLimitForNoMaskMatch should be updated", expectedUpper, actualUpper);
    }

    // -------------------------------------------------------------------------
    // 6. invocationCounter advances correctly in both branches
    // -------------------------------------------------------------------------

    @Test
    public void testInvocationCounterAdvances() {
        DefaultInvocationGate gate = new DefaultInvocationGate();

        long startCounter = gate.getInvocationCounter();

        // First call – maskMatch will be false because counter is 0 and mask is 0xF
        gate.isTooSoon(System.currentTimeMillis());
        long afterFirst = gate.getInvocationCounter();
        assertEquals("Counter should have incremented by 1", startCounter + 1, afterFirst);

        // Second call – still unlikely to match (counter = 1)
        gate.isTooSoon(System.currentTimeMillis());
        long afterSecond = gate.getInvocationCounter();
        assertEquals("Counter should have incremented again", afterFirst + 1, afterSecond);
    }

    // -------------------------------------------------------------------------
    // 7. Decrease mask does right‑shift by exactly two bits
    // -------------------------------------------------------------------------

    @Test
    public void testDecreaseMaskShiftExactlyTwoBits() throws Exception {
        long now = System.currentTimeMillis();
        DefaultInvocationGate gate = new DefaultInvocationGate(0L, 0L, now);

        // Set a mask where the low two bits are not all 1s to make the effect clear
        setPrivateField(gate, "mask", 0b10101010L); // 0xAA
        // Force a "too late" situation
        setPrivateField(gate, "upperLimitForNoMaskMatch", now - 1L);
        setPrivateField(gate, "invocationCounter", 0L); // ensure maskMatch == false

        gate.isTooSoon(now);
        // Expected: 0b10101010 >>> 2 == 0b00101010 (0x2A)
        assertEquals("Mask should be shifted right by two bits", 0b00101010L, gate.getMask());
    }

    // -------------------------------------------------------------------------
    // 8. Increase mask doubles and sets low bit (mask | 1)
    // -------------------------------------------------------------------------

    @Test
    public void testIncreaseMaskLogic() throws Exception {
        long now = System.currentTimeMillis();
        DefaultInvocationGate gate = new DefaultInvocationGate(0L, 0L, now);

        // Start with mask = 0b0100 (4)
        setPrivateField(gate, "mask", 0b0100L);
        // Force a mask match and a "too soon" situation
        setPrivateField(gate, "lowerLimitForMaskMatch", now + 10_000L);
        setPrivateField(gate, "invocationCounter", 0b0100L); // will match

        gate.isTooSoon(now);
        // Expected: (4 << 1) | 1 = 0b1000 | 0b0001 = 0b1001 (9)
        assertEquals("Mask should be increased to (mask<<1)|1", 0b1001L, gate.getMask());
    }
}
