package ch.qos.logback.core.recovery;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class RecoveryCoordinator_isTooSoon_Test {

    // small tolerance for timing differences
    private static final long TOLERANCE = 5L;

    private long baseTime;

    private RecoveryCoordinator rc;

    // example value
    public static final long BACKOFF_COEFFICIENT_MIN = 1_000L;

    /**
     * Multiplier applied to the back‑off after each successful recovery.
     */
    public static final long BACKOFF_MULTIPLIER = 2L;

    /**
     * The moment after which the next recovery may be attempted.
     */
    private long next;

    /**
     * Current back‑off interval.
     */
    private long backoffCoefficient;

    /**
     * The time used as the reference point (the time of construction).
     */
//     private final long origin;

    /**
     * Holds the "current" time for testing purposes.
     */
    private long testNow = -1L;

    @BeforeEach
    void setupBeforeEach() {
        // Use a deterministic base time for all tests
        baseTime = System.currentTimeMillis();
        rc = new RecoveryCoordinator(baseTime);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – helps GC in long test suites
        rc = null;
    }

    /**
     * Allows tests to inject a deterministic "current" time.
     *
     * @param now the time that {@link #isTooSoon()} should consider as "now".
     */
    public void setCurrentTime(long now) {
        this.testNow = now;
    }

    /**
     * Returns the time that should be considered as "now".
     */
    private long now() {
        return (testNow >= 0) ? testNow : System.currentTimeMillis();
    }

    /**
     * Determines whether a recovery attempt is still too soon.
     *
     * @return {@code true} if the current time is less than or equal to {@code next},
     *         otherwise {@code false} (recovery is allowed). When recovery is allowed
     *         the back‑off interval is increased for the next check.
     */
    public boolean isTooSoon() {
        long current = now();
        // Too soon if we are still before or exactly at the scheduled moment.
        if (current <= next) {
            return true;
        }
        // Recovery is allowed – increase the back‑off and recompute the next deadline.
        backoffCoefficient = Math.max(BACKOFF_COEFFICIENT_MIN, backoffCoefficient * BACKOFF_MULTIPLIER);
        next = origin + backoffCoefficient;
        return false;
    }

    /**
     * Returns the internally stored {@code next} value (for reflection tests).
     */
    public long getNext() {
        return next;
    }

    /**
     * Returns the current back‑off coefficient.
     */
    public long getBackoffCoefficient() {
        return backoffCoefficient;
    }

    /**
     * Returns the origin time supplied at construction.
     */
    public long getOrigin() {
        return origin;
    }

    @Test
    void shouldBeTooSoonImmediatelyAfterDefaultConstruction() {
        RecoveryCoordinator defaultRc = new RecoveryCoordinator();
        assertTrue(defaultRc.isTooSoon(), "A freshly constructed coordinator should report that recovery is too soon");
    }

    @Test
    void shouldBeTooSoonWhenCurrentTimeIsLessThanBackoff() {
        rc.setCurrentTime(baseTime + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN / 2);
        assertTrue(rc.isTooSoon(), "When the elapsed time is less than the minimum back‑off, recovery must be delayed");
    }

    @Test
    void shouldAllowRecoveryWhenCurrentTimeExceedsBackoff() {
        rc.setCurrentTime(baseTime + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 20);
        assertFalse(rc.isTooSoon(), "When the elapsed time exceeds the minimum back‑off, recovery should be permitted");
    }

    @Test
    void shouldTreatExactBackoffAsTooSoon() {
        rc.setCurrentTime(baseTime + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN);
        assertTrue(rc.isTooSoon(), "Exactly at the back‑off threshold recovery must still be considered too soon");
    }

    @Test
    void shouldDetectRecoveryNeededWhenJustBeyondBackoff() {
        rc.setCurrentTime(baseTime + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 1);
        assertFalse(rc.isTooSoon(), "Just beyond the back‑off threshold recovery should be allowed");
    }

    @Test
    void backoffShouldGrowAfterEachRecoveryNeeded() {
        // First call: exceed backoff -> recovery needed (returns false)
        rc.setCurrentTime(baseTime + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 1);
        assertFalse(rc.isTooSoon(), "First recovery should be needed");
        // Capture the new 'next' value indirectly by checking a time that is
        // between the previous backoff and the new, larger backoff.
        long firstBackoff = RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN;
        // expected growth
        long secondBackoff = firstBackoff * RecoveryCoordinator.BACKOFF_MULTIPLIER;
        // Time that is greater than first backoff but less than second backoff
        long intermediateTime = baseTime + firstBackoff + 10;
        rc.setCurrentTime(intermediateTime);
        assertTrue(rc.isTooSoon(), "After a recovery was needed, the back‑off should have increased, so an intermediate time must still be too soon");
        // Time that exceeds the new, larger backoff
        long beyondSecondBackoff = baseTime + secondBackoff + 1;
        rc.setCurrentTime(beyondSecondBackoff);
        assertFalse(rc.isTooSoon(), "When the larger back‑off is exceeded, recovery should be allowed again");
    }

    @Test
    void alternatingRecoveryDetectionOverMultipleIntervals() {
        long offset = RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN;
        for (int i = 0; i < 8; i++) {
            rc.setCurrentTime(baseTime + offset);
            if (i % 2 == 0) {
                // Even iteration: we expect recovery to be too soon (true)
                assertTrue(rc.isTooSoon(), "Iteration " + i + ": expected too soon at offset " + offset);
            } else {
                // Odd iteration: we expect recovery to be allowed (false)
                assertFalse(rc.isTooSoon(), "Iteration " + i + ": expected recovery allowed at offset " + offset);
            }
            // The backoff coefficient doubles each loop (as per class logic)
            offset *= 2;
        }
    }

    /**
     * Scenario: current time (now) is greater than the internally stored {@code next}.
     * Expected behaviour: {@code isTooSoon()} returns {@code false} and {@code next}
     * is updated to {@code now + backoffCoefficient}.
     */
    @Test
    void shouldReturnFalseWhenNowGreaterThanNextAndUpdateNext() throws Exception {
        // Force the internal clock to a known value
        rc.setCurrentTime(1_000L);
        // Use reflection to set the private field 'next' to a smaller value (500)
        Field nextField = RecoveryCoordinator.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.setLong(rc, 500L);
        // Invoke the method under test
        boolean result = rc.isTooSoon();
        // Verify the return value
        assertFalse(result, "When now > next, isTooSoon() should return false");
        // Verify that 'next' has been updated to a value greater than the current time
        long updatedNext = nextField.getLong(rc);
        assertTrue(updatedNext > 1_000L, "After a successful recovery, 'next' should be set to a time after now");
        // The back‑off coefficient must be at least the minimum defined constant
        long backoffUsed = updatedNext - 1_000L;
        assertTrue(backoffUsed >= RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN, "Backoff used should be at least the minimum coefficient");
    }

    /**
     * Scenario: current time (now) equals the internally stored {@code next}.
     * Expected behaviour: {@code isTooSoon()} returns {@code true} and {@code next}
     * remains unchanged.
     */
    @Test
    void shouldReturnTrueWhenNowEqualsNextAndLeaveNextUnchanged() throws Exception {
        // Force the internal clock to a known value
        rc.setCurrentTime(2_000L);
        // Set the private field 'next' to exactly the same value via reflection
        Field nextField = RecoveryCoordinator.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.setLong(rc, 2_000L);
        long before = nextField.getLong(rc);
        // Invoke the method under test
        boolean result = rc.isTooSoon();
        // Verify the return value
        assertTrue(result, "When now == next, isTooSoon() should return true");
        // Verify that 'next' has not changed
        long after = nextField.getLong(rc);
        assertEquals(before, after, "When now == next, the 'next' field must remain unchanged");
    }
}