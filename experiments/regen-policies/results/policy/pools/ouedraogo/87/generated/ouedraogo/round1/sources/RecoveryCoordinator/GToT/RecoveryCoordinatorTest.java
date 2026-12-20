package ch.qos.logback.core.recovery;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Comprehensive JUnit‑4 test suite for {@link RecoveryCoordinator}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public constructors and the {@code isTooSoon()} method (basic behaviour).</li>
 *   <li>Edge cases concerning the back‑off calculation (exact boundary, coefficient growth,
 *       and the maximum back‑off limit).</li>
 *   <li>Utility methods that are package‑private but reachable from the test class because it
 *       resides in the same package.</li>
 * </ul>
 *
 * No external mocking frameworks are used – the tests instantiate real {@code RecoveryCoordinator}
 * objects and manipulate time via the provided {@code setCurrentTime(...)} method or the
 * constructor that accepts an initial time.
 */
public class RecoveryCoordinatorTest {

    /** Helper to force the internal {@code currentTime} field. */
    private void forceCurrentTime(RecoveryCoordinator rc, long forcedTime) {
        rc.setCurrentTime(forcedTime);
    }

    /** Helper to read a private long field via reflection. */
    private long readPrivateLong(RecoveryCoordinator rc, String fieldName) throws Exception {
        Field f = RecoveryCoordinator.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.getLong(rc);
    }

    /** Helper to write a private long field via reflection (used only for sanity checks). */
    private void writePrivateLong(RecoveryCoordinator rc, String fieldName, long value) throws Exception {
        Field f = RecoveryCoordinator.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.setLong(rc, value);
    }

    /* ---------------------------------------------------------------------- */
    /* 1. BASIC CONSTRUCTOR & INITIAL STATE TESTS                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorInitialisesNextCorrectly() throws Exception {
        long fixedNow = 1_000_000L;               // arbitrary fixed point in time
        RecoveryCoordinator rc = new RecoveryCoordinator();
        // force the internal clock to a known value
        forceCurrentTime(rc, fixedNow);

        // The first call to isTooSoon() should report "too soon" because
        // next = fixedNow + BACKOFF_COEFFICIENT_MIN and we have not advanced time.
        assertTrue("Immediately after construction, should be too soon", rc.isTooSoon());

        // Verify that the internal 'next' equals fixedNow + BACKOFF_COEFFICIENT_MIN
        long expectedNext = fixedNow + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN;
        long actualNext = readPrivateLong(rc, "next");
        assertEquals("Initial 'next' value is incorrect", expectedNext, actualNext);
    }

    @Test
    public void testConstructorWithCurrentTimeParameter() throws Exception {
        long start = 5_000L;
        RecoveryCoordinator rc = new RecoveryCoordinator(start);

        // No need to call setCurrentTime – the constructor already fixed it.
        assertTrue(rc.isTooSoon()); // still too soon because we are exactly at start

        long expectedNext = start + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN;
        long actualNext = readPrivateLong(rc, "next");
        assertEquals("Constructor with time parameter did not initialise 'next' correctly",
                expectedNext, actualNext);
    }

    /* ---------------------------------------------------------------------- */
    /* 2. BASIC isTooSoon() LOGIC                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsTooSoonReturnsTrueWhenNowIsBeforeOrEqualNext() throws Exception {
        long now = 1000L;
        RecoveryCoordinator rc = new RecoveryCoordinator(now);
        // At construction, next = now + MIN
        assertTrue("isTooSoon should be true when now == start time", rc.isTooSoon());

        // Move time forward but still before next
        long beforeNext = now + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN - 1;
        forceCurrentTime(rc, beforeNext);
        assertTrue("isTooSoon should be true when now < next", rc.isTooSoon());
    }

    @Test
    public void testIsTooSoonReturnsFalseWhenNowExceedsNextAndUpdatesNext() throws Exception {
        long now = 2000L;
        RecoveryCoordinator rc = new RecoveryCoordinator(now);

        // Advance time beyond the initial 'next' value
        long afterNext = now + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 1;
        forceCurrentTime(rc, afterNext);

        assertFalse("isTooSoon should be false when now > next", rc.isTooSoon());

        // After a false return, 'next' must be updated to now + current back‑off coefficient
        long expectedBackoff = RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN; // first coefficient used
        long expectedNewNext = afterNext + expectedBackoff;
        long actualNewNext = readPrivateLong(rc, "next");
        assertEquals("Next was not updated correctly after a successful retry",
                expectedNewNext, actualNewNext);
    }

    /* ---------------------------------------------------------------------- */
    /* 3. BACK‑OFF COEFFICIENT GROWTH                                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testBackoffCoefficientGrowsByMultiplierUntilMax() throws Exception {
        long baseTime = 0L;
        RecoveryCoordinator rc = new RecoveryCoordinator(baseTime);

        long coeff = RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN;
        long max = RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX;
        long multiplier = RecoveryCoordinator.BACKOFF_MULTIPLIER;

        // We'll iterate enough times to exceed the max and then verify it caps.
        for (int i = 0; i < 10; i++) {   // 10 > 7 (the number of growth steps before hitting max)
            // Move time just past the current 'next' to trigger a false return.
            long currentNext = readPrivateLong(rc, "next");
            forceCurrentTime(rc, currentNext + 1);
            assertFalse("Iteration " + i + ": expected not too soon", rc.isTooSoon());

            // After the call, the back‑off coefficient should have been multiplied
            // (unless it already hit the maximum).
            coeff = Math.min(max, coeff * multiplier);
            long expectedNext = (currentNext + 1) + coeff; // now + new coefficient
            long actualNext = readPrivateLong(rc, "next");
            assertEquals("Iteration " + i + ": 'next' not computed with expected back‑off",
                    expectedNext, actualNext);
        }

        // Finally verify that the internal backOffCoefficient field never exceeds MAX.
        long finalCoeff = readPrivateLong(rc, "backOffCoefficient");
        assertTrue("Back‑off coefficient should not exceed defined maximum",
                finalCoeff <= max);
    }

    @Test
    public void testBackoffCoefficientStopsIncreasingAtMax() throws Exception {
        // Start with a time that will cause several growth steps.
        long start = 0L;
        RecoveryCoordinator rc = new RecoveryCoordinator(start);

        // Force enough cycles to reach the maximum.
        long max = RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX;
        long multiplier = RecoveryCoordinator.BACKOFF_MULTIPLIER;
        long coeff = RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN;

        while (coeff < max) {
            long next = readPrivateLong(rc, "next");
            forceCurrentTime(rc, next + 1);
            assertFalse(rc.isTooSoon());
            coeff = Math.min(max, coeff * multiplier);
        }

        // At this point coeff == max. One more successful retry should keep it at max.
        long nextBefore = readPrivateLong(rc, "next");
        forceCurrentTime(rc, nextBefore + 1);
        assertFalse(rc.isTooSoon());

        long finalCoeff = readPrivateLong(rc, "backOffCoefficient");
        assertEquals("Coefficient should stay at MAX after reaching it", max, finalCoeff);
    }

    /* ---------------------------------------------------------------------- */
    /* 4. EDGE CASE: exactly at the boundary (now == next)                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsTooSoonWhenNowEqualsNextReturnsTrue() throws Exception {
        long start = 12345L;
        RecoveryCoordinator rc = new RecoveryCoordinator(start);

        // Move time to exactly the computed 'next' value.
        long next = readPrivateLong(rc, "next");
        forceCurrentTime(rc, next);
        assertTrue("When now == next, isTooSoon should return true (still too soon)", rc.isTooSoon());
    }

    /* ---------------------------------------------------------------------- */
    /* 5. VERIFY setCurrentTime Works (package‑private method)                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetCurrentTimeOverridesSystemClock() throws Exception {
        RecoveryCoordinator rc = new RecoveryCoordinator();
        // Simulate a future time far beyond any back‑off window.
        long farFuture = System.currentTimeMillis() + 1_000_000L;
        forceCurrentTime(rc, farFuture);
        // With the time far in the future, isTooSoon must be false and next updated.
        assertFalse(rc.isTooSoon());
    }
}
