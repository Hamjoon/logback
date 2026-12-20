package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Comprehensive JUnit‑4 test suite for {@link DefaultInvocationGate}.
 *
 * The tests cover:
 * <ul>
 *   <li>normal flow of {@code isTooSoon}</li>
 *   <li>mask increase when calls happen too early</li>
 *   <li>mask decrease when calls happen too late</li>
 *   <li>boundary conditions for the mask (no overflow beyond {@code MAX_MASK})</li>
 *   <li>correct maintenance of {@code invocationCounter}</li>
 *   <li>behaviour with extreme (negative / very large) timestamps</li>
 * </ul>
 *
 * Only public / package‑private API of {@link DefaultInvocationGate} is used.
 * Private fields are accessed via reflection solely for verification purposes.
 */
public class DefaultInvocationGateTest {

    // -------------------------------------------------------------------------
    // Helper utilities
    // -------------------------------------------------------------------------

    /**
     * Returns the current value of the private {@code mask} field.
     */
    private long getPrivateMask(DefaultInvocationGate gate) throws Exception {
        Field maskField = DefaultInvocationGate.class.getDeclaredField("mask");
        maskField.setAccessible(true);
        return (Long) maskField.get(gate);
    }

    /**
     * Sets the private {@code mask} field to the supplied value.
     */
    private void setPrivateMask(DefaultInvocationGate gate, long value) throws Exception {
        Field maskField = DefaultInvocationGate.class.getDeclaredField("mask");
        maskField.setAccessible(true);
        maskField.set(gate, value);
    }

    // -------------------------------------------------------------------------
    // 1. Basic behaviour – first call (mask not matched)
    // -------------------------------------------------------------------------

    @Test
    public void testIsTooSoon_FirstCall_ReturnsTrueAndDoesNotChangeMask() throws Exception {
        // use deterministic constructor so we can control the limits
        DefaultInvocationGate gate = new DefaultInvocationGate(10, 80, 0L);

        // first invocation: counter = 0, mask = DEFAULT_MASK (0xF)
        boolean result = gate.isTooSoon(0L);
        assertTrue("First call should be considered 'too soon' (mask not matched)", result);

        // mask must stay unchanged
        assertEquals("Mask must stay at default after first call", DefaultInvocationGate.DEFAULT_MASK,
                getPrivateMask(gate));

        // invocation counter must have been incremented to 1
        assertEquals(1L, gate.getInvocationCounter());
    }

    // -------------------------------------------------------------------------
    // 2. Mask match – early call triggers mask increase
    // -------------------------------------------------------------------------

    @Test
    public void testMaskIncrease_WhenTooSoonAndMaskMatched() throws Exception {
        // minDelay = 10, maxDelay = 80, start time = 0
        DefaultInvocationGate gate = new DefaultInvocationGate(10, 80, 0L);

        // First call – mask not matched, just to advance the counter
        gate.isTooSoon(0L); // counter becomes 1

        // Second call – counter = 1, mask = 0xF, (1 & 0xF) != 0xF => still not matched
        // To force a mask match we need a mask where (counter & mask) == mask.
        // Use a tiny mask (1) to make it easier.
        setPrivateMask(gate, 1L); // mask = 1

        // Now the next call will have counter = 2 (old value 2 after increment)
        // but the expression uses the *old* value, so we need the old value == 1.
        // Therefore we call once more to set counter to 2, then call again.
        gate.isTooSoon(0L); // counter becomes 3, old value 2 (no match)
        // At this point counter = 3, we call again; old value = 3, 3 & 1 == 1 => match
        boolean result = gate.isTooSoon(5L); // currentTime < lowerLimit (10)

        // Because mask matched and we are too early, mask should increase:
        // old mask = 1 => new mask = (1 << 1) | 1 = 3
        assertEquals("Mask should have increased to 3", 3L, getPrivateMask(gate));

        // The method should return false because the work must be skipped now
        assertFalse("When mask matches, isTooSoon must return false", result);
    }

    // -------------------------------------------------------------------------
    // 3. Mask match – call after lower limit (no increase)
    // -------------------------------------------------------------------------

    @Test
    public void testMaskMatch_NoIncreaseWhenCurrentTimeAfterLowerLimit() throws Exception {
        DefaultInvocationGate gate = new DefaultInvocationGate(10, 80, 0L);
        setPrivateMask(gate, 1L); // tiny mask to guarantee a match soon

        // Advance counter so that the next call will be a mask match
        gate.isTooSoon(0L); // counter = 1
        gate.isTooSoon(0L); // counter = 2 (old value 1, 1 & 1 == 1 => match)

        // Use a currentTime that is *after* the lower limit (10)
        boolean result = gate.isTooSoon(15L);

        // Mask must stay unchanged (still 1)
        assertEquals("Mask must remain unchanged when call occurs after lower limit",
                1L, getPrivateMask(gate));

        // Result must be false (mask matched)
        assertFalse("When mask matches, isTooSoon must return false", result);
    }

    // -------------------------------------------------------------------------
    // 4. No mask match – late call triggers mask decrease
    // -------------------------------------------------------------------------

    @Test
    public void testMaskDecrease_WhenTooLateAndMaskNotMatched() throws Exception {
        // Start with default mask (0xF)
        DefaultInvocationGate gate = new DefaultInvocationGate(10, 80, 0L);

        // First call: mask not matched, counter becomes 1
        gate.isTooSoon(0L);

        // Second call: still not matched (counter 1 & 0xF != 0xF)
        // Use a currentTime that is greater than the upper limit (80)
        boolean result = gate.isTooSoon(100L);

        // Mask should have been decreased: 0xF >>> 2 = 0x3
        assertEquals("Mask should have decreased to 3", 3L, getPrivateMask(gate));

        // Method must return false because it performed a decrease
        assertFalse("When too late and mask not matched, isTooSoon must return false", result);
    }

    // -------------------------------------------------------------------------
    // 5. Mask never exceeds MAX_MASK
    // -------------------------------------------------------------------------

    @Test
    public void testMaskNeverExceedsMaxMask() throws Exception {
        DefaultInvocationGate gate = new DefaultInvocationGate(10, 80, 0L);

        // Force mask to MAX_MASK
        setPrivateMask(gate, DefaultInvocationGate.MAX_MASK);

        // Prepare a situation where mask would try to increase:
        // Use a tiny mask match (any value works because increaseMask checks the limit first)
        // Ensure maskMatch == true by setting counter appropriately.
        // Counter is currently 0; we can just call once with maskMatch false,
        // then set counter manually via reflection to a value that will match.
        // For simplicity, we set mask to MAX_MASK (all low bits 1) so any counter
        // with lower bits all 1 will match. Set counter to MAX_MASK.
        Field counterField = DefaultInvocationGate.class.getDeclaredField("invocationCounter");
        counterField.setAccessible(true);
        counterField.setLong(gate, DefaultInvocationGate.MAX_MASK);

        // Now invoke isTooSoon with a time earlier than the lower limit to trigger increase attempt
        boolean result = gate.isTooSoon(0L); // maskMatch will be true

        // Mask must stay at MAX_MASK
        assertEquals("Mask must stay at MAX_MASK after attempted increase", DefaultInvocationGate.MAX_MASK,
                getPrivateMask(gate));

        // Result should be false (mask matched)
        assertFalse("When mask matches, isTooSoon must return false", result);
    }

    // -------------------------------------------------------------------------
    // 6. Invocation counter reflects number of calls
    // -------------------------------------------------------------------------

    @Test
    public void testInvocationCounter_IncrementsCorrectly() {
        DefaultInvocationGate gate = new DefaultInvocationGate(10, 80, 0L);

        // Call isTooSoon five times with arbitrary timestamps
        for (int i = 0; i < 5; i++) {
            gate.isTooSoon(i * 5L);
        }

        // Counter should be exactly 5 (incremented once per call)
        assertEquals("Invocation counter must equal number of calls", 5L, gate.getInvocationCounter());
    }

    // -------------------------------------------------------------------------
    // 7. Extreme timestamps (negative and very large values)
    // -------------------------------------------------------------------------

    @Test
    public void testExtremeTimestamps() {
        // Use very small (negative) current time
        DefaultInvocationGate gateNeg = new DefaultInvocationGate(10, 80, -1000L);
        boolean resultNeg = gateNeg.isTooSoon(-1500L); // far before lower limit
        assertTrue("With negative currentTime far before limits, should be 'too soon'", resultNeg);

        // Use very large current time (close to Long.MAX_VALUE)
        long hugeTime = Long.MAX_VALUE - 10;
        DefaultInvocationGate gateHuge = new DefaultInvocationGate(10, 80, hugeTime - 100);
        // First call to set limits
        gateHuge.isTooSoon(hugeTime - 90);
        // Second call with a time beyond the upper limit (overflow safe)
        boolean resultHuge = gateHuge.isTooSoon(hugeTime + 200);
        assertFalse("With huge currentTime beyond upper limit, should trigger mask decrease and return false",
                resultHuge);
    }

}
