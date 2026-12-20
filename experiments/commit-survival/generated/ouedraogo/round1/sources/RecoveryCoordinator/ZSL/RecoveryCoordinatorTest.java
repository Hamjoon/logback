package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.RecoveryCoordinator;
import org.junit.Test;
import static org.junit.Assert.*;

public class RecoveryCoordinatorTest {

    /**
     * Verify that the constructor that receives an explicit current time
     * sets the internal “next” deadline to {@code currentTime + BACKOFF_COEFFICIENT_MIN}
     * and that the back‑off coefficient is multiplied by {@code BACKOFF_MULTIPLIER}
     * after construction.
     */
    @Test
    public void testConstructorInitialStateAndFirstBackoff() {
        long start = 0L;
        RecoveryCoordinator rc = new RecoveryCoordinator(start);

        // At the exact construction time we are still “too soon”.
        rc.setCurrentTime(start);
        assertTrue("Immediately after construction isTooSoon() must be true", rc.isTooSoon());

        // Advance to exactly start + BACKOFF_COEFFICIENT_MIN (20).  isTooSoon should still be true
        // because the implementation uses a strict '>' comparison.
        rc.setCurrentTime(start + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN);
        assertTrue("At the boundary (now == next) the call must still be true (too soon)", rc.isTooSoon());

        // One millisecond later we should be allowed to proceed (returns false).
        rc.setCurrentTime(start + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 1);
        assertFalse("When now > next we must get false (not too soon)", rc.isTooSoon());

        // After the first successful attempt the back‑off coefficient should have been
        // multiplied by BACKOFF_MULTIPLIER (20 * 4 = 80).  The next deadline is now + 80.
        // Verify that we are again “too soon” at the new deadline and only become false
        // after we cross it.
        long afterFirst = start + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 1; // time when we got false
        rc.setCurrentTime(afterFirst);
        assertTrue("Immediately after a successful call we are again too soon", rc.isTooSoon());

        rc.setCurrentTime(afterFirst + 80); // exactly at the new deadline
        assertTrue("At the new deadline (now == next) we must still be too soon", rc.isTooSoon());

        rc.setCurrentTime(afterFirst + 80 + 1);
        assertFalse("One millisecond after the new deadline we must be allowed again", rc.isTooSoon());
    }

    /**
     * Verify the strict ‘>’ logic of {@code isTooSoon()}.
     * When the current time equals the internally stored “next” value the method must
     * still return {@code true}.
     */
    @Test
    public void testIsTooSoonStrictGreater() {
        long start = 1000L;
        RecoveryCoordinator rc = new RecoveryCoordinator(start);

        // The internal “next” is start + 20.
        long boundary = start + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN;

        rc.setCurrentTime(boundary);
        assertTrue("At exact boundary (now == next) isTooSoon must be true", rc.isTooSoon());

        rc.setCurrentTime(boundary + 1);
        assertFalse("When now > next we must get false", rc.isTooSoon());
    }

    /**
     * Walk through many back‑off cycles and verify that the coefficient grows
     * by the multiplier until it reaches {@code BACKOFF_COEFFICIENT_MAX},
     * after which it stays constant.
     */
    @Test
    public void testBackoffCoefficientGrowthAndMaximum() {
        long start = 0L;
        RecoveryCoordinator rc = new RecoveryCoordinator(start);

        // Expected back‑off values (the amount added to “now” when a call returns false,
        // i.e. the coefficient used for the interval).  The first interval uses the
        // minimum value (20).  After each successful interval the coefficient is multiplied
        // by 4 until the maximum is reached.
        long[] expected = new long[] {
                20L,                     // initial interval (constructor)
                80L,                     // 20 * 4
                320L,                    // 80 * 4
                1280L,                   // 320 * 4
                5120L,                   // 1280 * 4
                20480L,                  // 5120 * 4
                81920L,                  // 20480 * 4
                RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX, // reached max
                RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX, // stays at max afterwards
                RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX  // stays at max afterwards
        };

        long previousFalseTime = start; // time at which the previous false occurred (or start for the first)
        int observed = 0;

        // We will keep iterating until we have observed as many intervals as we have expectations.
        while (observed < expected.length) {
            // Increment time one millisecond at a time until isTooSoon() returns false.
            // The loops are tiny (max ~ 327 680 iterations) and acceptable for a unit test.
            long now = rc.getCurrentTime(); // using the internal method via reflection is not allowed,
                                            // so we keep our own “now” variable.
            // The coordinator’s current time is whatever we last forced via setCurrentTime.
            // We start from the last known time and step forward.
            while (true) {
                rc.setCurrentTime(now);
                if (!rc.isTooSoon()) {
                    break; // we have crossed the “next” deadline
                }
                now++;
            }

            // At this point `now` is the first time that caused isTooSoon() to return false.
            // The back‑off interval that was used equals (now - previousFalseTime - 1)
            // because the method returns false only when now > next, i.e. we needed
            // to go one millisecond past the exact deadline.
            long observedBackoff = now - previousFalseTime - 1;
            assertEquals("Back‑off coefficient at step " + observed, expected[observed], observedBackoff);

            // Prepare for the next iteration.
            previousFalseTime = now;
            observed++;
        }
    }

    /**
     * Ensure that calling {@code setCurrentTime()} directly influences the
     * behaviour of {@code isTooSoon()} without affecting other internal state.
     */
    @Test
    public void testSetCurrentTimeAffectsBehaviour() {
        RecoveryCoordinator rc = new RecoveryCoordinator();

        // Force a time far in the future – we must get false because now > next.
        long farFuture = System.currentTimeMillis() + 1_000_000L;
        rc.setCurrentTime(farFuture);
        assertFalse("With a forced far‑future time, isTooSoon must be false", rc.isTooSoon());

        // Immediately after a false, the next deadline is set to now + current back‑off.
        // The back‑off after construction is 20 (multiplied to 80 internally).
        // Therefore the next deadline should be farFuture + 20.
        // We test the boundary condition.
        rc.setCurrentTime(farFuture + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN);
        assertTrue("Exactly at the new deadline we must still be too soon", rc.isTooSoon());

        rc.setCurrentTime(farFuture + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 1);
        assertFalse("One millisecond after the new deadline we must be allowed again", rc.isTooSoon());
    }
}
