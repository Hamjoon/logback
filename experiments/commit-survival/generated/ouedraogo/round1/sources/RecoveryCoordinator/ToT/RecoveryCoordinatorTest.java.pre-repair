package ch.qos.logback.core.recovery;

import org.junit.Test;
import static org.junit.Assert.*;

public class RecoveryCoordinatorTest {

    /**
     * Helper that creates a coordinator with a known start time and
     * checks that the first {@code next} instant is startTime + BACKOFF_COEFFICIENT_MIN.
     */
    @Test
    public void testConstructorInitializesNextCorrectly() {
        long start = 1_000L;
        RecoveryCoordinator rc = new RecoveryCoordinator(start);

        // At this point next = start + 20.  Use a time that is still before next.
        rc.setCurrentTime(start + 10L);
        assertTrue("isTooSoon() must be true when current time is before the first back‑off deadline",
                rc.isTooSoon());

        // Move just past the deadline (need > next, not >=)
        rc.setCurrentTime(start + 20L + 1L);
        assertFalse("isTooSoon() must be false when current time exceeds the first back‑off deadline",
                rc.isTooSoon());
    }

    /**
     * Verify that when the current time is still before the scheduled {@code next},
     * {@code isTooSoon()} returns {@code true} and does **not** advance the deadline.
     */
    @Test
    public void testIsTooSoonBeforeNextReturnsTrueAndKeepsNext() {
        long base = 5_000L;
        RecoveryCoordinator rc = new RecoveryCoordinator(base);

        // 10 ms before the deadline
        rc.setCurrentTime(base + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN - 10L);
        assertTrue(rc.isTooSoon());

        // Still before the same deadline (no change expected)
        rc.setCurrentTime(base + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN - 1L);
        assertTrue(rc.isTooSoon());
    }

    /**
     * When the current time passes the deadline, {@code isTooSoon()} must return {@code false}
     * and recompute a new deadline using the *current* back‑off coefficient.
     * The next call (still before the new deadline) must return {@code true}.
     */
    @Test
    public void testIsTooSoonAfterNextReturnsFalseAndUpdatesNext() {
        long base = 0L;
        RecoveryCoordinator rc = new RecoveryCoordinator(base);

        // Pass the first deadline (+1 to be > next)
        rc.setCurrentTime(base + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 1L);
        assertFalse(rc.isTooSoon()); // should be false and schedule next = now + 20

        // The new deadline is now + 20 (the coefficient used before it was multiplied)
        long afterFirstFalse = base + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 1L;
        long expectedNext = afterFirstFalse + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN;

        // One millisecond before the new deadline → still true
        rc.setCurrentTime(expectedNext - 1L);
        assertTrue(rc.isTooSoon());

        // Exactly at the deadline → still true (condition is >, not >=)
        rc.setCurrentTime(expectedNext);
        assertTrue(rc.isTooSoon());

        // One millisecond after the deadline → false again
        rc.setCurrentTime(expectedNext + 1L);
        assertFalse(rc.isTooSoon());
    }

    /**
     * The back‑off coefficient must grow by a factor of {@code BACKOFF_MULTIPLIER}
     * after each successful “too soon” failure (i.e. after each {@code false} result).
     * This test walks through several cycles and checks the interval between
     * successive failures.
     */
    @Test
    public void testBackoffCoefficientGrowth() {
        long start = 0L;
        RecoveryCoordinator rc = new RecoveryCoordinator(start);

        long now = start;
        long coeff = RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN; // 20

        for (int i = 0; i < 5; i++) {
            // Move just past the current deadline to trigger a false
            now = now + coeff + 1L;
            rc.setCurrentTime(now);
            assertFalse("Iteration " + i + ": expected false because now > next", rc.isTooSoon());

            // After the false, the next deadline is now + coeff (the coeff *before* multiplication)
            long expectedNext = now + coeff;
            // Verify that a time just before the new deadline yields true
            rc.setCurrentTime(expectedNext - 1L);
            assertTrue("Iteration " + i + ": expected true just before the next deadline", rc.isTooSoon());

            // Prepare for the next loop: the coefficient is multiplied by BACKOFF_MULTIPLIER
            coeff = Math.min(coeff * RecoveryCoordinator.BACKOFF_MULTIPLIER,
                             RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX);
        }
    }

    /**
     * The back‑off coefficient must never exceed {@code BACKOFF_COEFFICIENT_MAX}.
     * This test drives the coordinator until the maximum is reached and then
     * verifies that further intervals stay at the maximum value.
     */
    @Test
    public void testBackoffCoefficientCapsAtMaximum() {
        long start = 0L;
        RecoveryCoordinator rc = new RecoveryCoordinator(start);

        long now = start;
        long coeff = RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN;

        // Keep triggering false until we hit the maximum coefficient
        while (coeff < RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX) {
            now = now + coeff + 1L;          // go past the deadline
            rc.setCurrentTime(now);
            assertFalse(rc.isTooSoon());

            // Next interval is the current coeff (before multiplication)
            long expectedNext = now + coeff;
            rc.setCurrentTime(expectedNext - 1L);
            assertTrue(rc.isTooSoon());

            // Update for next iteration (the class multiplies after each false)
            coeff = Math.min(coeff * RecoveryCoordinator.BACKOFF_MULTIPLIER,
                             RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX);
        }

        // At this point coeff == MAX. One more false should keep the interval at MAX.
        now = now + coeff + 1L;
        rc.setCurrentTime(now);
        assertFalse(rc.isTooSoon());

        long expectedNext = now + coeff; // should still be MAX
        rc.setCurrentTime(expectedNext - 1L);
        assertTrue(rc.isTooSoon());

        // Verify that another step still uses the maximum interval
        now = expectedNext + 1L;
        rc.setCurrentTime(now);
        assertFalse(rc.isTooSoon());

        // The interval after this false must still be MAX
        long expectedNext2 = now + RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX;
        rc.setCurrentTime(expectedNext2 - 1L);
        assertTrue(rc.isTooSoon());
    }

    /**
     * Ensure that {@code setCurrentTime} overrides the system clock.
     * The default constructor uses {@code System.currentTimeMillis()}, which
     * cannot be reliably tested.  By calling {@code setCurrentTime} we force
     * the coordinator to use the supplied value.
     */
    @Test
    public void testSetCurrentTimeOverridesSystemClock() {
        // Use the no‑arg constructor (system time) but immediately overwrite it.
        RecoveryCoordinator rc = new RecoveryCoordinator();
        long forced = 123_456L;
        rc.setCurrentTime(forced);

        // The first deadline is forced + 20
        rc.setCurrentTime(forced + 10L);
        assertTrue("With forced time before deadline, should be true", rc.isTooSoon());

        rc.setCurrentTime(forced + 20L + 1L);
        assertFalse("With forced time after deadline, should be false", rc.isTooSoon());
    }
}
