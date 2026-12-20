package ch.qos.logback.core.recovery;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;

/**
 * Comprehensive unit tests for {@link RecoveryCoordinator}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correct initialization of internal state by both constructors.</li>
 *   <li>Behaviour of {@code isTooSoon()} under different time scenarios.</li>
 *   <li>Growth of the back‑off coefficient and its capping at {@code BACKOFF_COEFFICIENT_MAX}.</li>
 *   <li>Effect of {@code setCurrentTime(...)} on subsequent calculations.</li>
 *   <li>Boundary condition when the current time equals the scheduled {@code next} time.</li>
 * </ul>
 *
 * Private fields are accessed via reflection solely for verification purposes.
 */
public class RecoveryCoordinatorTest {

    /** Helper to read a private long field from a {@link RecoveryCoordinator} instance. */
    private long getPrivateLongField(RecoveryCoordinator rc, String fieldName) throws Exception {
        Field f = RecoveryCoordinator.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.getLong(rc);
    }

    /** Helper to set a private long field (used only for resetting state in a test). */
    private void setPrivateLongField(RecoveryCoordinator rc, String fieldName, long value) throws Exception {
        Field f = RecoveryCoordinator.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.setLong(rc, value);
    }

    @Test
    public void testConstructorWithForcedTimeInitializesNextAndBackoff() throws Exception {
        long forcedTime = 1_000L;
        RecoveryCoordinator rc = new RecoveryCoordinator(forcedTime);

        // After construction: next = forcedTime + BACKOFF_COEFFICIENT_MIN (20)
        long expectedNext = forcedTime + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN;
        long actualNext = getPrivateLongField(rc, "next");
        assertEquals("next should be initial time + min backoff", expectedNext, actualNext);

        // backOffCoefficient should have been multiplied once (20 -> 80)
        long expectedCoeffAfterCtor = RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN * RecoveryCoordinator.BACKOFF_MULTIPLIER;
        long actualCoeff = getPrivateLongField(rc, "backOffCoefficient");
        assertEquals("backOffCoefficient should be multiplied after ctor", expectedCoeffAfterCtor, actualCoeff);
    }

    @Test
    public void testIsTooSoonReturnsTrueWhenBeforeNext() throws Exception {
        long start = 0L;
        RecoveryCoordinator rc = new RecoveryCoordinator(start);
        // At construction next = 0 + 20 = 20
        assertTrue("Immediately after construction, should be too soon", rc.isTooSoon());

        // Verify that internal state has NOT advanced the back‑off coefficient
        long coeff = getPrivateLongField(rc, "backOffCoefficient");
        long expectedCoeff = RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN * RecoveryCoordinator.BACKOFF_MULTIPLIER; // 80
        assertEquals("Coefficient should stay unchanged when 'too soon'", expectedCoeff, coeff);
    }

    @Test
    public void testIsTooSoonReturnsFalseWhenAfterNextAndUpdatesBackoff() throws Exception {
        long start = 0L;
        RecoveryCoordinator rc = new RecoveryCoordinator(start);

        // Move time just beyond the first scheduled 'next' (20)
        rc.setCurrentTime(21L);
        assertFalse("When current time > next, should NOT be too soon", rc.isTooSoon());

        // After a successful (not‑too‑soon) call, next should be updated using the
        // back‑off coefficient that was current at that moment (80)
        long expectedBackoffUsed = RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN * RecoveryCoordinator.BACKOFF_MULTIPLIER; // 80
        long expectedNext = 21L + expectedBackoffUsed;
        long actualNext = getPrivateLongField(rc, "next");
        assertEquals("next should be advanced by the backoff coefficient used", expectedNext, actualNext);

        // The coefficient itself should have been multiplied again (80 -> 320)
        long expectedCoeffAfterUpdate = expectedBackoffUsed * RecoveryCoordinator.BACKOFF_MULTIPLIER; // 320
        long actualCoeff = getPrivateLongField(rc, "backOffCoefficient");
        assertEquals("backOffCoefficient should be multiplied after successful isTooSoon", expectedCoeffAfterUpdate, actualCoeff);
    }

    @Test
    public void testIsTooSoonBoundaryAtExactNext() throws Exception {
        long start = 500L;
        RecoveryCoordinator rc = new RecoveryCoordinator(start);
        // At construction: next = start + 20 = 520
        rc.setCurrentTime(520L); // exactly equal to next
        assertTrue("When current time equals next, should still be considered 'too soon'", rc.isTooSoon());
    }

    @Test
    public void testBackoffGrowthUntilMaximumAndCapping() throws Exception {
        long start = 0L;
        RecoveryCoordinator rc = new RecoveryCoordinator(start);

        // Helper to fetch the current back‑off coefficient (the value that will be used
        // for the NEXT interval). Since the private field holds the *next* multiplier,
        // we retrieve it via reflection.
        long coeff = getPrivateLongField(rc, "backOffCoefficient");

        // Loop until the coefficient reaches the static maximum.
        while (coeff < RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX) {
            // Advance time just past the current 'next' to trigger the update.
            long currentNext = getPrivateLongField(rc, "next");
            rc.setCurrentTime(currentNext + 1);
            assertFalse("Expect false because we are past 'next'", rc.isTooSoon());

            // Capture the coefficient that was used for this update (it is the value
            // of 'coeff' *before* the internal multiplication).
            long usedBackoff = coeff;
            long expectedNext = (currentNext + 1) + usedBackoff;
            long actualNext = getPrivateLongField(rc, "next");
            assertEquals("next should be advanced by the used backoff value", expectedNext, actualNext);

            // Read the new coefficient for the next loop iteration.
            coeff = getPrivateLongField(rc, "backOffCoefficient");
        }

        // At this point coeff should be equal to the defined maximum.
        assertEquals("Coefficient must have reached the defined maximum",
                RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX, coeff);

        // One more iteration to ensure it does NOT exceed the max.
        long lastNext = getPrivateLongField(rc, "next");
        rc.setCurrentTime(lastNext + 1);
        assertFalse("After reaching max, still not too soon", rc.isTooSoon());

        // The coefficient should stay at max.
        long coeffAfterMax = getPrivateLongField(rc, "backOffCoefficient");
        assertEquals("Coefficient must stay capped at max", RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX, coeffAfterMax);

        // The next interval should also be incremented by the max value (not larger).
        long expectedNextAfterMax = (lastNext + 1) + RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX;
        long actualNextAfterMax = getPrivateLongField(rc, "next");
        assertEquals("next should be increased by max backoff, not exceed it", expectedNextAfterMax, actualNextAfterMax);
    }

    @Test
    public void testSetCurrentTimeOverridesSystemClock() throws Exception {
        // Use the default constructor (which uses System.currentTimeMillis()).
        // Immediately replace the internal time with a known value.
        RecoveryCoordinator rc = new RecoveryCoordinator();
        rc.setCurrentTime(12345L);

        // The next value was calculated during construction using the system time.
        // For deterministic verification we reset 'next' to a known baseline.
        setPrivateLongField(rc, "next", 12345L + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN);

        // At this exact moment we are at the boundary (now == next), expect true.
        assertTrue(rc.isTooSoon());

        // Advance time beyond 'next' and verify false.
        rc.setCurrentTime(12345L + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 1);
        assertFalse(rc.isTooSoon());
    }
}
