package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Comprehensive JUnit‑4 test suite for {@link DefaultInvocationGate}.
 *
 * The tests cover:
 * <ul>
 *   <li>public constructors and methods</li>
 *   <li>normal functional behaviour of {@code isTooSoon}</li>
 *   <li>edge cases that trigger mask increase / decrease</li>
 *   <li>boundary conditions for the mask (upper limit, lower limit, zero)</li>
 *   <li>correct handling of the invocation counter</li>
 * </ul>
 */
public class DefaultInvocationGateTest {

    /** Helper to set a private field via reflection. */
    private static void setPrivateField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** Helper to read a private field via reflection. */
    private static Object getPrivateField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // -----------------------------------------------------------------------
    // 1. Public constructors & simple getters
    // -----------------------------------------------------------------------

    @Test
    public void testConstructorWithDefaults() {
        // Use the three‑arg constructor so that we can control the “now” value.
        long now = 0L;
        DefaultInvocationGate gate = new DefaultInvocationGate(
                DefaultInvocationGate.MASK_INCREASE_THRESHOLD,
                DefaultInvocationGate.MASK_DECREASE_THRESHOLD,
                now);

        // mask should be the default one
        assertEquals(DefaultInvocationGate.DEFAULT_MASK, gate.getMask());

        // limits must be calculated from the supplied “now”
        assertEquals(now + DefaultInvocationGate.MASK_INCREASE_THRESHOLD,
                gate.lowerLimitForMaskMatch);
        assertEquals(now + DefaultInvocationGate.MASK_DECREASE_THRESHOLD,
                gate.upperLimitForNoMaskMatch);
    }

    @Test
    public void testConstructorWithCustomThresholds() {
        long now = 12345L;
        long min = 50L;
        long max = 400L;
        DefaultInvocationGate gate = new DefaultInvocationGate(min, max, now);

        assertEquals(now + min, gate.lowerLimitForMaskMatch);
        assertEquals(now + max, gate.upperLimitForNoMaskMatch);
    }

    // -----------------------------------------------------------------------
    // 2. Basic behaviour of isTooSoon (no mask change)
    // -----------------------------------------------------------------------

    @Test
    public void testIsTooSoon_ReturnsTrueWhenNoMaskMatchAndWithinLimits() {
        DefaultInvocationGate gate = new DefaultInvocationGate(100, 800, 0);
        // first call: invocationCounter == 0, mask = 0xF → maskMatch == false
        // currentTime = 0 which is < lowerLimit (100) but we are in the “else” branch,
        // only the “> upperLimit” test matters, so it returns true.
        assertTrue(gate.isTooSoon(0));
        // mask must stay unchanged
        assertEquals(DefaultInvocationGate.DEFAULT_MASK, gate.getMask());
        // counter must have been incremented once
        assertEquals(1L, gate.getInvocationCounter());
    }

    // -----------------------------------------------------------------------
    // 3. Mask‑match path – increaseMask()
    // -----------------------------------------------------------------------

    @Test
    public void testIsTooSoon_MaskMatch_IncreasesMaskWhenTooSoon() throws Exception {
        DefaultInvocationGate gate = new DefaultInvocationGate(100, 800, 0);
        // Force invocationCounter to be just before a mask match (15 → 0xF)
        setPrivateField(gate, "invocationCounter", (long) (DefaultInvocationGate.DEFAULT_MASK - 1));

        // currentTime is *before* the lower limit, therefore increaseMask() must run
        long currentTime = 50L; // < lowerLimit (100)
        assertFalse(gate.isTooSoon(currentTime)); // maskMatch → false result

        // Expected new mask: (0xF << 1) | 1 = 0x1F
        assertEquals(0x1FL, gate.getMask());

        // Limits must have been refreshed
        assertEquals(currentTime + DefaultInvocationGate.MASK_INCREASE_THRESHOLD,
                gate.lowerLimitForMaskMatch);
        assertEquals(currentTime + DefaultInvocationGate.MASK_DECREASE_THRESHOLD,
                gate.upperLimitForNoMaskMatch);
    }

    @Test
    public void testIsTooSoon_MaskMatch_NoIncreaseWhenNotTooSoon() throws Exception {
        DefaultInvocationGate gate = new DefaultInvocationGate(100, 800, 0);
        setPrivateField(gate, "invocationCounter", (long) (DefaultInvocationGate.DEFAULT_MASK - 1));

        // currentTime is after the lower limit → no increase
        long currentTime = 150L; // >= lowerLimit (100)
        assertFalse(gate.isTooSoon(currentTime)); // maskMatch → false result

        // mask stays the same
        assertEquals(DefaultInvocationGate.DEFAULT_MASK, gate.getMask());
    }

    // -----------------------------------------------------------------------
    // 4. No‑mask‑match path – decreaseMask()
    // -----------------------------------------------------------------------

    @Test
    public void testIsTooSoon_NoMaskMatch_DecreasesMaskWhenTooLate() throws Exception {
        DefaultInvocationGate gate = new DefaultInvocationGate(100, 800, 0);
        // Ensure maskMatch is false (counter = 0)
        setPrivateField(gate, "invocationCounter", 0L);

        // Provide a currentTime that is past the upper limit
        long currentTime = 1000L; // > upperLimit (800)
        assertFalse(gate.isTooSoon(currentTime)); // returns false after decreasing

        // Expected new mask: 0xF >>> 2 = 0x3
        assertEquals(0x3L, gate.getMask());

        // Limits refreshed
        assertEquals(currentTime + DefaultInvocationGate.MASK_INCREASE_THRESHOLD,
                gate.lowerLimitForMaskMatch);
        assertEquals(currentTime + DefaultInvocationGate.MASK_DECREASE_THRESHOLD,
                gate.upperLimitForNoMaskMatch);
    }

    @Test
    public void testDecreaseMaskDoesNotUnderflowBelowZero() throws Exception {
        DefaultInvocationGate gate = new DefaultInvocationGate(100, 800, 0);
        // Set mask to the smallest possible non‑zero value
        setPrivateField(gate, "mask", 1L);
        // Ensure we are in the “no‑mask‑match & too late” branch
        setPrivateField(gate, "invocationCounter", 0L);
        long currentTime = 1000L; // > upper limit
        assertFalse(gate.isTooSoon(currentTime));

        // 1 >>> 2 == 0
        assertEquals(0L, gate.getMask());
    }

    // -----------------------------------------------------------------------
    // 5. Edge case – mask already at MAX_MASK
    // -----------------------------------------------------------------------

    @Test
    public void testMaskDoesNotExceedMaxMask() throws Exception {
        DefaultInvocationGate gate = new DefaultInvocationGate(100, 800, 0);
        // Force mask to MAX_MASK
        setPrivateField(gate, "mask", (long) DefaultInvocationGate.MAX_MASK);
        // Force a mask match
        setPrivateField(gate, "invocationCounter", (long) (DefaultInvocationGate.MAX_MASK - 1));

        // currentTime < lower limit → the code will attempt to increase,
        // but the guard (mask >= MAX_MASK) must prevent it.
        long currentTime = 50L;
        assertFalse(gate.isTooSoon(currentTime));

        // mask must stay at MAX_MASK
        assertEquals((long) DefaultInvocationGate.MAX_MASK, gate.getMask());
    }

    // -----------------------------------------------------------------------
    // 6. Invocation counter should monotonically increase
    // -----------------------------------------------------------------------

    @Test
    public void testInvocationCounterIncrementsCorrectly() {
        DefaultInvocationGate gate = new DefaultInvocationGate(100, 800, 0);
        int calls = 20;
        for (int i = 0; i < calls; i++) {
            gate.isTooSoon(0);
        }
        assertEquals((long) calls, gate.getInvocationCounter());
    }

    // -----------------------------------------------------------------------
    // 7. Verify public method signatures (compile‑time sanity check)
    // -----------------------------------------------------------------------

    @Test
    public void testPublicMethodSignaturesExist() throws Exception {
        // constructor signatures
        DefaultInvocationGate.class.getConstructor();
        DefaultInvocationGate.class.getConstructor(long.class, long.class, long.class);

        // public methods
        assertNotNull(DefaultInvocationGate.class.getMethod("isTooSoon", long.class));
        assertNotNull(DefaultInvocationGate.class.getMethod("getInvocationCounter"));
    }
}
