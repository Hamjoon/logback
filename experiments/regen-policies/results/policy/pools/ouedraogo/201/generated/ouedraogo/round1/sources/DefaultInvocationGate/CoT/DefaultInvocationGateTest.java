package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Comprehensive JUnit 4 tests for {@link DefaultInvocationGate}.
 */
public class DefaultInvocationGateTest {

    // -------------------------------------------------------------------------
    // Helper methods for reflection access to private fields
    // -------------------------------------------------------------------------

    private void setLongField(Object target, String fieldName, long value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.setLong(target, value);
    }

    private long getLongField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.getLong(target);
    }

    // -------------------------------------------------------------------------
    // 1. Basic public method signatures (extracted from the source)
    // -------------------------------------------------------------------------
    // public DefaultInvocationGate()
    // public DefaultInvocationGate(long minDelayThreshold, long maxDelayThreshold, long currentTime)
    // public boolean isTooSoon(long currentTime)
    // public long getInvocationCounter()
    // -------------------------------------------------------------------------

    // -------------------------------------------------------------------------
    // 2. Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testDefaultConstructorInitialState() {
        DefaultInvocationGate gate = new DefaultInvocationGate();
        // mask should be DEFAULT_MASK = 0xF
        assertEquals(0xF, gate.getMask());
        // invocation counter starts at 0
        assertEquals(0L, gate.getInvocationCounter());
    }

    @Test
    public void testIsTooSoon_FirstCall_ReturnsTrueAndIncrementsCounter() {
        // use a deterministic current time (0) for reproducibility
        DefaultInvocationGate gate = new DefaultInvocationGate(100, 800, 0);
        boolean result = gate.isTooSoon(0);
        // First call is a non‑mask match, therefore method returns !maskMatch == true
        assertTrue(result);
        // counter must have been incremented exactly once
        assertEquals(1L, gate.getInvocationCounter());
    }

    @Test
    public void testGetInvocationCounter_IncrementsCorrectly() {
        DefaultInvocationGate gate = new DefaultInvocationGate(100, 800, 0);
        // call 5 times
        for (int i = 0; i < 5; i++) {
            gate.isTooSoon(i);
        }
        assertEquals(5L, gate.getInvocationCounter());
    }

    // -------------------------------------------------------------------------
    // 3. Edge‑case and exception‑handling tests
    // -------------------------------------------------------------------------

    /**
     * When a mask match occurs and the current time is still before the
     * lower limit, the gate must increase its mask (unless it is already at
     * MAX_MASK). This test forces a mask match and verifies the increase.
     */
    @Test
    public void testMaskIncrease_OnEarlyInvocation() throws Exception {
        DefaultInvocationGate gate = new DefaultInvocationGate(100, 800, 0);
        // Force a mask‑match on the next call by setting invocationCounter = mask
        setLongField(gate, "invocationCounter", gate.getMask());

        // currentTime = 0 is earlier than lowerLimit (lowerLimit = 0 + minDelayThreshold = 100)
        boolean result = gate.isTooSoon(0);

        // maskMatch => method returns false
        assertFalse(result);

        // Expected new mask: (0xF << 1) | 1 = 0x1F
        assertEquals(0x1FL, gate.getMask());
    }

    /**
     * Verify that the mask is **not** increased when it already equals MAX_MASK.
     */
    @Test
    public void testMaskIncreaseDoesNotOverflowWhenAtMaxMask() throws Exception {
        DefaultInvocationGate gate = new DefaultInvocationGate(100, 800, 0);
        // Set mask to MAX_MASK (0xFFFF) via reflection
        setLongField(gate, "mask", 0xFFFFL);
        // Force mask‑match
        setLongField(gate, "invocationCounter", 0xFFFFL);

        // Early invocation (currentTime < lower limit) would normally trigger increase
        boolean result = gate.isTooSoon(0);

        // Result must be false (maskMatch) and mask must stay at MAX_MASK
        assertFalse(result);
        assertEquals(0xFFFFL, gate.getMask());
    }

    /**
     * When no mask match occurs and the current time exceeds the upper limit,
     * the gate must decrease its mask.
     */
    @Test
    public void testMaskDecrease_OnLateInvocation() throws Exception {
        DefaultInvocationGate gate = new DefaultInvocationGate(100, 800, 0);
        // Ensure we are in a non‑mask‑match situation (counter = 0)
        // upperLimit = currentTime0 + maxDelayThreshold = 800
        long lateTime = 1000L; // > 800, should trigger decrease
        boolean result = gate.isTooSoon(lateTime);

        // No mask match => result should be true (!maskMatch)
        assertTrue(result);

        // Expected new mask: 0xF >>> 2 = 0x3
        assertEquals(0x3L, gate.getMask());
    }

    /**
     * Verify that decreasing the mask can bring it down to zero.
     */
    @Test
    public void testMaskDecreaseCanBecomeZero() throws Exception {
        DefaultInvocationGate gate = new DefaultInvocationGate(100, 800, 0);
        // Set mask to a small value that will become zero after right‑shift by 2
        setLongField(gate, "mask", 0x2L); // binary 10

        // Force a non‑mask‑match and a late time to trigger decrease
        long lateTime = 1000L;
        boolean result = gate.isTooSoon(lateTime);

        assertTrue(result);
        assertEquals(0L, gate.getMask());
    }

    /**
     * Verify that after a mask increase the internal limits are refreshed
     * correctly (lowerLimit = now + minDelayThreshold, upperLimit = now + maxDelayThreshold).
     */
    @Test
    public void testLimitsAreUpdatedAfterMaskMatch() throws Exception {
        long baseTime = 5000L;
        long minDelay = 50L;
        long maxDelay = 400L;
        DefaultInvocationGate gate = new DefaultInvocationGate(minDelay, maxDelay, baseTime);

        // Force mask‑match
        setLongField(gate, "invocationCounter", gate.getMask());

        // Call with a time earlier than lower limit to trigger increase
        gate.isTooSoon(baseTime + 10L);

        // After the call the limits should be based on the *current* time used in the call
        long expectedLower = (baseTime + 10L) + minDelay;
        long expectedUpper = (baseTime + 10L) + maxDelay;

        assertEquals(expectedLower, getLongField(gate, "lowerLimitForMaskMatch"));
        assertEquals(expectedUpper, getLongField(gate, "upperLimitForNoMaskMatch"));
    }

    /**
     * Verify that after a mask decrease the limits are also refreshed.
     */
    @Test
    public void testLimitsAreUpdatedAfterMaskDecrease() throws Exception {
        long baseTime = 2000L;
        long minDelay = 100L;
        long maxDelay = 800L;
        DefaultInvocationGate gate = new DefaultInvocationGate(minDelay, maxDelay, baseTime);

        // Force a non‑mask‑match situation and a late time (> upper limit) to trigger decrease
        long lateTime = baseTime + maxDelay + 500L; // definitely > upper limit
        gate.isTooSoon(lateTime);

        long expectedLower = lateTime + minDelay;
        long expectedUpper = lateTime + maxDelay;

        assertEquals(expectedLower, getLongField(gate, "lowerLimitForMaskMatch"));
        assertEquals(expectedUpper, getLongField(gate, "upperLimitForNoMaskMatch"));
    }

    // -------------------------------------------------------------------------
    // 4. Additional sanity checks
    // -------------------------------------------------------------------------

    @Test
    public void testMultipleMaskIncreasesUntilMax() throws Exception {
        DefaultInvocationGate gate = new DefaultInvocationGate(10, 20, 0);
        // Repeatedly force early mask matches to push the mask toward MAX_MASK
        for (int i = 0; i < 20; i++) {
            // set counter to current mask to guarantee a match
            setLongField(gate, "invocationCounter", gate.getMask());
            gate.isTooSoon(0); // early time -> increase
            if (gate.getMask() == 0xFFFFL) {
                break;
            }
        }
        assertEquals(0xFFFFL, gate.getMask());
    }

    @Test
    public void testInvocationCounterWrapsCorrectlyAfterManyCalls() throws Exception {
        DefaultInvocationGate gate = new DefaultInvocationGate(100, 800, 0);
        // Simulate a large number of calls (more than Integer.MAX_VALUE) using reflection
        setLongField(gate, "invocationCounter", Long.MAX_VALUE - 5);
        for (int i = 0; i < 10; i++) {
            gate.isTooSoon(i);
        }
        // Counter should have increased by 10 without throwing
        assertEquals(Long.MAX_VALUE + 5, gate.getInvocationCounter());
    }
}
