package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Comprehensive JUnit‑4 test suite for {@link DefaultInvocationGate}.
 */
public class DefaultInvocationGateTest {

    /**
     * Helper that advances the gate's internal counter until the next
     * {@code maskMatch} (i.e. {@code (counter & mask) == mask}) occurs.
     *
     * @param gate the gate under test
     * @param time the current time supplied to {@code isTooSoon}
     */
    private void advanceToMaskMatch(DefaultInvocationGate gate, long time) {
        // The mask is 0xF by default, so the first match occurs when counter == 15.
        // We simply call isTooSoon enough times; the return value is irrelevant.
        while (true) {
            long before = gate.getInvocationCounter();
            boolean result = gate.isTooSoon(time);
            long after = gate.getInvocationCounter();
            // counter is incremented inside isTooSoon irrespective of the return value
            // When (before & mask) == mask the method will return false.
            if ((before & gate.getMask()) == gate.getMask()) {
                // we have just hit the mask match
                break;
            }
        }
    }

    @Test
    public void testMaskIncreaseWhenTooSoon() throws Exception {
        // thresholds: increase if less than 100ms, decrease if >800ms
        long start = 1_000L;
        DefaultInvocationGate gate = new DefaultInvocationGate(100L, 800L, start);

        // Bring the counter to a mask‑match situation (counter % 16 == 15)
        advanceToMaskMatch(gate, start + 200L); // any time within limits

        // At this point maskMatch == true and limits have been updated to
        // lower = (start+200)+100, upper = (start+200)+800
        long lowerLimit = getPrivateField(gate, "lowerLimitForMaskMatch", Long.class);
        // Choose a time just before the lower limit to force an increase
        long tooSoonTime = lowerLimit - 1;

        long oldMask = gate.getMask();
        boolean result = gate.isTooSoon(tooSoonTime);

        // mask should have grown: (oldMask << 1) | 1
        long expectedMask = (oldMask << 1) | 1L;
        assertEquals("Mask should increase when invocation is too soon", expectedMask, gate.getMask());

        // Since maskMatch was true, isTooSoon must return false
        assertFalse("isTooSoon should return false on mask match", result);
    }

    @Test
    public void testMaskDoesNotIncreaseBeyondMax() throws Exception {
        // Initialise gate with tiny thresholds so we can trigger increase quickly
        DefaultInvocationGate gate = new DefaultInvocationGate(10L, 80L, 0L);

        // Force mask to be just below MAX_MASK using reflection
        setPrivateField(gate, "mask", (long) (DefaultInvocationGate.MAX_MASK - 1));

        // Advance to a mask‑match
        advanceToMaskMatch(gate, 5L);

        // Current lower limit is (currentTime + minDelayThreshold)
        long lower = getPrivateField(gate, "lowerLimitForMaskMatch", Long.class);
        long timeJustBeforeLower = lower - 1;

        // This call would try to increase the mask, but it is already at MAX_MASK‑1,
        // so after the shift‑or‑1 operation it becomes exactly MAX_MASK.
        gate.isTooSoon(timeJustBeforeLower);
        assertEquals("Mask should become MAX_MASK after increase", DefaultInvocationGate.MAX_MASK, gate.getMask());

        // One more mask‑match with time still before the new lower limit should NOT increase beyond MAX_MASK
        advanceToMaskMatch(gate, timeJustBeforeLower);
        long lowerAgain = getPrivateField(gate, "lowerLimitForMaskMatch", Long.class);
        gate.isTooSoon(lowerAgain - 1);
        assertEquals("Mask must stay at MAX_MASK and not overflow", DefaultInvocationGate.MAX_MASK, gate.getMask());
    }

    @Test
    public void testMaskDecreaseWhenTimeExceeded() throws Exception {
        // Use the default mask (0xF) and thresholds
        DefaultInvocationGate gate = new DefaultInvocationGate(100L, 800L, 0L);

        // Ensure we are in a state where maskMatch is false.
        // The first call (counter=0) yields maskMatch false.
        long beforeMask = gate.getMask();
        long beforeCounter = gate.getInvocationCounter();

        // Call with a time far beyond the upper limit to trigger decrease.
        long farFuture = 10_000L; // well beyond upperLimit (0+800)
        boolean result = gate.isTooSoon(farFuture);

        // After a decrease, mask should be shifted right by 2 bits.
        long expectedMask = beforeMask >>> DefaultInvocationGate.MASK_DECREASE_RIGHT_SHIFT_COUNT;
        assertEquals("Mask should be decreased via unsigned right shift", expectedMask, gate.getMask());

        // The method should return false because the early‑return path is taken.
        assertFalse("isTooSoon should return false when time exceeds upper limit", result);
    }

    @Test
    public void testMaskDecreaseShiftLogic() throws Exception {
        DefaultInvocationGate gate = new DefaultInvocationGate(100L, 800L, 0L);

        // Set mask to a known value (e.g., 0xF) via reflection
        setPrivateField(gate, "mask", 0xFL);

        // Force a situation where maskMatch is false and time > upper limit
        long future = 1_000L; // > 0 + 800
        gate.isTooSoon(future); // this will trigger a decrease

        long expected = 0xF >>> 2; // unsigned shift
        assertEquals("Mask should be right‑shifted by 2 bits", expected, gate.getMask());
    }

    @Test
    public void testInvocationCounterAdvancesCorrectly() {
        DefaultInvocationGate gate = new DefaultInvocationGate(100L, 800L, 0L);
        long startCounter = gate.getInvocationCounter();

        // Call isTooSoon a few times with a normal time value
        for (int i = 0; i < 5; i++) {
            gate.isTooSoon(50L);
        }

        long afterCounter = gate.getInvocationCounter();
        assertEquals("Invocation counter must increase by the number of calls", startCounter + 5, afterCounter);
    }

    @Test
    public void testIsTooSoonReturnValuesForVariousScenarios() {
        DefaultInvocationGate gate = new DefaultInvocationGate(100L, 800L, 0L);

        // 1. maskMatch false, time within limits -> should return true (not too soon)
        assertTrue("When maskMatch false and within limits, should return true", gate.isTooSoon(50L));

        // 2. maskMatch false, time beyond upper limit -> should return false (decrease triggered)
        assertFalse("When time exceeds upper limit, should return false", gate.isTooSoon(1_000L));

        // 3. maskMatch true (force by advancing counter) with time > lower limit -> should return false
        // Advance counter to maskMatch
        advanceToMaskMatch(gate, 1_200L);
        // Use a time after the newly set lower limit
        long lower = getPrivateField(gate, "lowerLimitForMaskMatch", Long.class);
        assertFalse("When maskMatch true, should return false regardless of time", gate.isTooSoon(lower + 10L));
    }

    // -------------------------------------------------------------------------
    // Reflection utilities (private helpers – not part of the public API)
    // -------------------------------------------------------------------------

    /**
     * Retrieves a private field value via reflection.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getPrivateField(Object target, String fieldName, Class<T> type) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return (T) f.get(target);
    }

    /**
     * Sets a private field value via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, long value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.setLong(target, value);
    }
}
