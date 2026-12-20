package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SimpleInvocationGateTest {

    // ------------------------------------------------------------------------
    // 1. Public methods extracted from SimpleInvocationGate
    // ------------------------------------------------------------------------
    // SimpleInvocationGate()
    // SimpleInvocationGate(Duration anIncrement)
    // boolean isTooSoon(long currentTime)   // from InvocationGate
    // ------------------------------------------------------------------------

    /**
     * Verify that the default constructor uses DEFAULT_INCREMENT (60 seconds)
     * and that the first invocation is allowed (returns false) while a second
     * invocation with the same timestamp is rejected (returns true).
     */
    @Test
    public void testDefaultConstructorBehavior() {
        SimpleInvocationGate gate = new SimpleInvocationGate(); // uses DEFAULT_INCREMENT
        long now = System.currentTimeMillis();

        // first call – should be allowed
        assertFalse("First call should not be 'too soon'", gate.isTooSoon(now));

        // second call with the same timestamp – should be rejected
        assertTrue("Second call with same time should be 'too soon'", gate.isTooSoon(now));
    }

    /**
     * Verify that a custom increment works as expected.
     */
    @Test
    public void testCustomIncrement() {
        Duration increment = Duration.buildBySeconds(5); // 5 seconds
        SimpleInvocationGate gate = new SimpleInvocationGate(increment);
        long now = 1_000L; // deterministic time

        // first call – allowed
        assertFalse(gate.isTooSoon(now));

        // immediate second call – too soon
        assertTrue(gate.isTooSoon(now));

        // after the increment period – allowed again
        long later = now + increment.getMilliseconds();
        assertFalse(gate.isTooSoon(later));
    }

    /**
     * The contract states that a special sentinel value of -1 means
     * “time unavailable”. The gate must always return false for this value.
     */
    @Test
    public void testTimeUnavailableReturnsFalse() {
        SimpleInvocationGate gate = new SimpleInvocationGate();
        assertFalse("When currentTime == -1 the gate must return false", gate.isTooSoon(-1L));
    }

    /**
     * When the same timestamp is supplied twice, the first call should succeed
     * (return false) and the second call should be considered “too soon”
     * (return true). This tests the basic state‑transition logic.
     */
    @Test
    public void testTooSoonAfterSameTimestamp() {
        SimpleInvocationGate gate = new SimpleInvocationGate(Duration.buildByMilliseconds(100));
        long now = 5000L;

        assertFalse(gate.isTooSoon(now)); // first call -> false
        assertTrue(gate.isTooSoon(now));  // second call with same time -> true
    }

    /**
     * After the configured duration has elapsed, the gate must allow a new
     * invocation again (return false). This verifies the “reset” behaviour.
     */
    @Test
    public void testResetAfterDuration() {
        Duration inc = Duration.buildByMilliseconds(200);
        SimpleInvocationGate gate = new SimpleInvocationGate(inc);
        long t0 = 1000L;

        assertFalse(gate.isTooSoon(t0));               // first call – allowed
        assertTrue(gate.isTooSoon(t0 + 50));           // still within window – too soon
        assertFalse(gate.isTooSoon(t0 + inc.getMilliseconds())); // exactly at next boundary – allowed
    }

    /**
     * A zero‑length increment should never block subsequent calls because the
     * “next” timestamp never moves forward. Both calls should therefore return false.
     */
    @Test
    public void testZeroIncrementAlwaysFalse() {
        SimpleInvocationGate gate = new SimpleInvocationGate(Duration.buildByMilliseconds(0));
        long now = 12345L;

        assertFalse(gate.isTooSoon(now));
        assertFalse(gate.isTooSoon(now)); // still false because next == now
        assertFalse(gate.isTooSoon(now + 1)); // also false
    }

    /**
     * Passing {@code null} as the increment to the constructor is not allowed.
     * The constructor itself does not guard against it, therefore a subsequent
     * call to {@code isTooSoon} must throw a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testNullDurationThrowsNPE() {
        SimpleInvocationGate gate = new SimpleInvocationGate(null);
        gate.isTooSoon(System.currentTimeMillis()); // triggers NPE inside isTooSoon
    }

    /**
     * Verify that the implementation does not crash when the addition of
     * {@code currentTime} and {@code increment} overflows the {@code long}
     * range. The method should simply return {@code false} on the first call
     * (because the compare‑and‑set succeeds) and not throw any exception.
     */
    @Test
    public void testOverflowDoesNotThrow() {
        // Choose a current time close to Long.MAX_VALUE and a positive increment
        long nearMax = Long.MAX_VALUE - 10L;
        Duration hugeInc = Duration.buildByMilliseconds(20L); // will overflow

        SimpleInvocationGate gate = new SimpleInvocationGate(hugeInc);
        // The call must not throw; we only assert the boolean result
        boolean firstResult = gate.isTooSoon(nearMax);
        assertFalse("First call should return false even if overflow occurs", firstResult);

        // A second call with the same timestamp will now see a negative next value,
        // therefore the gate will again return false (no exception).
        boolean secondResult = gate.isTooSoon(nearMax);
        assertFalse("Second call should also return false without throwing", secondResult);
    }

    /**
     * Ensure that the gate respects the public static constant
     * {@code DEFAULT_INCREMENT}. The constant equals 60 seconds.
     */
    @Test
    public void testDefaultIncrementConstant() {
        assertEquals("DEFAULT_INCREMENT should be 60 seconds",
                60_000L, SimpleInvocationGate.DEFAULT_INCREMENT.getMilliseconds());
    }
}
