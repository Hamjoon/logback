package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Comprehensive JUnit4 test suite for {@link DefaultInvocationGate}.
 */
public class DefaultInvocationGateTest {

    /**
     * Verify default construction values.
     */
    @Test
    public void testDefaultConstruction() {
        DefaultInvocationGate gate = new DefaultInvocationGate();
        assertThat("Default mask should be DEFAULT_MASK (0xF)", gate.getMask(), is((long) DefaultInvocationGate.DEFAULT_MASK));
        assertEquals("Invocation counter should start at 0", 0L, gate.getInvocationCounter());
    }

    /**
     * Helper to set a private long field via reflection.
     */
    private void setPrivateLongField(Object target, String fieldName, long value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.setLong(target, value);
    }

    /**
     * Helper to get a private long field via reflection.
     */
    private long getPrivateLongField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.getLong(target);
    }

    /**
     * Helper to invoke a private method with no arguments via reflection.
     */
    private void invokePrivateMethod(Object target, String methodName) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName);
        m.setAccessible(true);
        m.invoke(target);
    }

    /**
     * Test the mask‑match path: when the mask matches and the current time is
     * earlier than the lower limit, the mask should be increased.
     */
    @Test
    public void testMaskMatchIncreasesMask() throws Exception {
        // Use small thresholds to keep numbers readable.
        long minDelay = 10L;
        long maxDelay = 80L;
        long startTime = 0L;

        DefaultInvocationGate gate = new DefaultInvocationGate(minDelay, maxDelay, startTime);
        // Sanity check initial mask.
        assertThat(gate.getMask(), is((long) DefaultInvocationGate.DEFAULT_MASK));

        // Call isTooSoon 14 times with a time that is safely after the lower
        // limit, so no mask increase occurs.
        for (int i = 0; i < 14; i++) {
            boolean result = gate.isTooSoon(20L);
            // For these calls maskMatch is false, and we are not too late,
            // therefore the method should return true (i.e., "too soon").
            assertTrue("Call " + i + " should return true", result);
        }

        // At this point invocationCounter == 14.
        assertEquals(14L, gate.getInvocationCounter());

        // The next call will cause maskMatch == true (counter == 15).
        // Provide a currentTime that is smaller than the current lower limit
        // (which after the previous call is 30) to trigger increaseMask().
        boolean result = gate.isTooSoon(25L);
        assertFalse("Mask‑match call should return false", result);

        // Verify mask has been increased: (0xF << 1) | 1 == 0x1F.
        assertThat(gate.getMask(), is(0x1FL));

        // Verify limits have been updated.
        long expectedLower = 25L + minDelay;
        long expectedUpper = 25L + maxDelay;
        assertEquals(expectedLower, getPrivateLongField(gate, "lowerLimitForMaskMatch"));
        assertEquals(expectedUpper, getPrivateLongField(gate, "upperLimitForNoMaskMatch"));
    }

    /**
     * Test the non‑mask‑match path where the call occurs after the upper limit,
     * causing the mask to be decreased.
     */
    @Test
    public void testMaskMatchFalseDecreasesMask() throws Exception {
        DefaultInvocationGate gate = new DefaultInvocationGate();

        // Force a known mask value via reflection.
        setPrivateLongField(gate, "mask", 0xFFL); // 255
        // Set limits so that the next call is considered "too late".
        setPrivateLongField(gate, "upperLimitForNoMaskMatch", 100L);
        setPrivateLongField(gate, "lowerLimitForMaskMatch", 0L); // irrelevant here

        // Ensure the next invocation does NOT hit a mask match.
        // With mask 0xFF, a match would require the low 8 bits of the counter to be 0xFF.
        // The counter starts at 0, so the first call will not match.
        boolean result = gate.isTooSoon(200L); // > upper limit
        assertFalse("When too late, method should return false", result);

        // DecreaseMask shifts right by 2 bits: 0xFF >>> 2 == 0x3F.
        assertThat(gate.getMask(), is(0x3FL));

        // Verify limits have been refreshed.
        long minDelay = getPrivateLongField(gate, "minDelayThreshold");
        long maxDelay = getPrivateLongField(gate, "maxDelayThreshold");
        assertEquals(200L + minDelay, getPrivateLongField(gate, "lowerLimitForMaskMatch"));
        assertEquals(200L + maxDelay, getPrivateLongField(gate, "upperLimitForNoMaskMatch"));
    }

    /**
     * Directly test the private increaseMask() method via reflection,
     * especially the boundary condition where the mask is already at MAX_MASK.
     */
    @Test
    public void testIncreaseMaskBoundary() throws Exception {
        DefaultInvocationGate gate = new DefaultInvocationGate();

        // Set mask to MAX_MASK.
        setPrivateLongField(gate, "mask", DefaultInvocationGate.MAX_MASK);
        // Invoke increaseMask() via reflection.
        invokePrivateMethod(gate, "increaseMask");
        // Mask must stay at MAX_MASK.
        assertEquals(DefaultInvocationGate.MAX_MASK, gate.getMask());
    }

    /**
     * Directly test the private decreaseMask() method via reflection.
     */
    @Test
    public void testDecreaseMaskOperation() throws Exception {
        DefaultInvocationGate gate = new DefaultInvocationGate();

        // Set a known mask value.
        long initialMask = 0b101100L; // 44 decimal
        setPrivateLongField(gate, "mask", initialMask);
        // Invoke decreaseMask().
        invokePrivateMethod(gate, "decreaseMask");
        // Expected: logical right shift by 2.
        long expected = initialMask >>> DefaultInvocationGate.MASK_DECREASE_RIGHT_SHIFT_COUNT;
        assertEquals(expected, gate.getMask());
    }

    /**
     * Verify that the invocation counter is incremented on every call,
     * regardless of the path taken.
     */
    @Test
    public void testInvocationCounterIncrements() {
        DefaultInvocationGate gate = new DefaultInvocationGate();

        // Call a mixture of paths.
        gate.isTooSoon(0L);   // maskMatch false, not too late → true
        gate.isTooSoon(1000L); // maskMatch false, too late → false (decrease)
        // Perform enough calls to hit a mask match.
        for (int i = 0; i < 15; i++) {
            gate.isTooSoon(0L);
        }

        // The counter should have been incremented exactly 17 times.
        assertEquals(17L, gate.getInvocationCounter());
    }

    /**
     * Ensure that when maskMatch is false and we are not past the upper limit,
     * the method returns true (i.e., "too soon").
     */
    @Test
    public void testMaskMatchFalseWithinWindowReturnsTrue() {
        DefaultInvocationGate gate = new DefaultInvocationGate();

        // Set upper limit far in the future.
        setPrivateLongField(gate, "upperLimitForNoMaskMatch", 10_000L);
        // First call: maskMatch will be false, currentTime far below upper limit.
        boolean result = gate.isTooSoon(0L);
        assertTrue("Expected true when mask does not match and we are within the window", result);
    }
}
