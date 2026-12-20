package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit tests for {@link DefaultInvocationGate}.
 */
public class DefaultInvocationGateTest {

    private static final long MIN_DELAY = 100L;
    private static final long MAX_DELAY = 800L;
    private static final long BASE_TIME = 1_000L;

    /**
     * Helper that creates a {@link DefaultInvocationGate} with deterministic
     * time limits.
     */
    private DefaultInvocationGate newGate(long currentTime) {
        return new DefaultInvocationGate(MIN_DELAY, MAX_DELAY, currentTime);
    }

    /**
     * Sets a private long field on the given object via reflection.
     */
    private void setPrivateLongField(Object target, String fieldName, long value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.setLong(target, value);
    }

    @Test
    public void testIncreaseMaskWhenCallIsTooSoon() throws Exception {
        // Construct gate with known limits (lower = BASE_TIME + MIN_DELAY)
        DefaultInvocationGate gate = newGate(BASE_TIME);

        // Force a series of calls where the current time is *earlier* than the
        // lower limit, so that when a mask‑match occurs the mask must be increased.
        long earlyTime = BASE_TIME + 50; // < lowerLimit (BASE_TIME + 100)

        // The default mask is 0xF (15). A mask‑match occurs when
        // (invocationCounter & mask) == mask, i.e. every 16th call.
        for (int i = 0; i < DefaultInvocationGate.DEFAULT_MASK + 1; i++) {
            boolean result = gate.isTooSoon(earlyTime);
            // The method returns false on a mask‑match; true otherwise.
            // The exact boolean value is not important for this test.
        }

        // After the 16th call the mask must have been increased.
        assertEquals(0x1F, gate.getMask()); // (0xF << 1) | 1 = 0x1F
    }

    @Test
    public void testNoIncreaseWhenNotTooSoon() throws Exception {
        DefaultInvocationGate gate = newGate(BASE_TIME);

        // Use a time that is *after* the lower limit, therefore no increase.
        long afterLower = BASE_TIME + MIN_DELAY + 10;

        // Advance the counter until a mask‑match occurs.
        for (int i = 0; i < DefaultInvocationGate.DEFAULT_MASK + 1; i++) {
            gate.isTooSoon(afterLower);
        }

        // Mask must stay at its default value.
        assertEquals(DefaultInvocationGate.DEFAULT_MASK, gate.getMask());
    }

    @Test
    public void testDecreaseMaskWhenDelayTooLong() throws Exception {
        DefaultInvocationGate gate = newGate(BASE_TIME);

        // Use a time that is *after* the upper limit, forcing a decrease.
        long afterUpper = BASE_TIME + MAX_DELAY + 10; // > upperLimit

        // Ensure the first call does NOT produce a mask‑match.
        // invocationCounter starts at 0, mask is 0xF, so (0 & 0xF) != 0xF.
        boolean result = gate.isTooSoon(afterUpper);
        assertFalse("isTooSoon should return false when mask is decreased", result);

        // Mask should have been shifted right by 2 bits.
        assertEquals(0x3, gate.getMask()); // 0xF >>> 2 = 0x3
    }

    @Test
    public void testNoDecreaseWhenWithinDelay() throws Exception {
        DefaultInvocationGate gate = newGate(BASE_TIME);

        // Use a time that is *before* the upper limit, no decrease should happen.
        long beforeUpper = BASE_TIME + 10; // < upperLimit (BASE_TIME + 800)

        // Call until a mask‑match occurs, but keep the time within the window.
        for (int i = 0; i < DefaultInvocationGate.DEFAULT_MASK + 1; i++) {
            gate.isTooSoon(beforeUpper);
        }

        // Mask must stay unchanged.
        assertEquals(DefaultInvocationGate.DEFAULT_MASK, gate.getMask());
    }

    @Test
    public void testMaskNeverExceedsMaximum() throws Exception {
        DefaultInvocationGate gate = newGate(BASE_TIME);

        // Directly set the mask to one less than the maximum allowed value.
        setPrivateLongField(gate, "mask", DefaultInvocationGate.MAX_MASK - 1);

        // Ensure a mask‑match occurs while the call is still “too soon”.
        long earlyTime = BASE_TIME + 10; // < lower limit

        // We need the mask‑match condition; calculate how many calls are needed.
        // With mask = MAX_MASK - 1 (all bits 1 except the most significant),
        // the mask‑match occurs when (counter & mask) == mask.
        // The simplest way is to loop a sufficient number of times.
        for (int i = 0; i < 0x10000; i++) { // 65536 iterations is safe
            boolean result = gate.isTooSoon(earlyTime);
            // Once the mask has been increased, the loop will exit.
            if (gate.getMask() > DefaultInvocationGate.MAX_MASK - 1) {
                break;
            }
        }

        // The mask must never become greater than MAX_MASK.
        assertTrue("Mask should not exceed MAX_MASK",
                gate.getMask() <= DefaultInvocationGate.MAX_MASK);
        // If the mask was increased it should be exactly MAX_MASK (since
        // increaseMask caps at MAX_MASK).
        if (gate.getMask() > DefaultInvocationGate.MAX_MASK - 1) {
            assertEquals(DefaultInvocationGate.MAX_MASK, gate.getMask());
        }
    }

    @Test
    public void testInvocationCounterAdvances() {
        DefaultInvocationGate gate = newGate(BASE_TIME);
        long start = gate.getInvocationCounter();

        // Perform a few calls with arbitrary timestamps.
        gate.isTooSoon(BASE_TIME + 10);
        gate.isTooSoon(BASE_TIME + 20);
        gate.isTooSoon(BASE_TIME + 30);

        long after = gate.getInvocationCounter();
        assertEquals(start + 3, after);
    }

    @Test
    public void testIsTooSoonReturnValues() {
        DefaultInvocationGate gate = newGate(BASE_TIME);

        // 1. mask‑match false, within upper limit → should return true.
        boolean first = gate.isTooSoon(BASE_TIME + 10);
        assertTrue("Expected true when mask does not match and we are within delay window", first);

        // 2. mask‑match false, after upper limit → should return false.
        boolean second = gate.isTooSoon(BASE_TIME + MAX_DELAY + 100);
        assertFalse("Expected false when mask does not match and we are past the upper limit", second);

        // 3. mask‑match true (after enough calls) → should always return false.
        // Advance counter to a mask‑match situation.
        for (int i = 0; i < DefaultInvocationGate.DEFAULT_MASK; i++) {
            gate.isTooSoon(BASE_TIME + 10);
        }
        // This call is a mask‑match.
        boolean third = gate.isTooSoon(BASE_TIME + 10);
        assertFalse("Expected false on a mask match", third);
    }
}
